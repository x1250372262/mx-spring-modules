/**
 * 本地静态服务（仅用于开发调试）
 * ------------------------------------------------------------------
 * 用法：
 *   node dev-server.js                  # 默认 http://0.0.0.0:5173
 *   node dev-server.js 8080             # 指定端口
 *   node dev-server.js 7894 --https     # 再额外监听 https://0.0.0.0:7895
 *
 * 为什么手机一定要 --https：
 *   浏览器只在“安全上下文”里才给摄像头，也就是 HTTPS 或 localhost。
 *   电脑上开 http://localhost:5173 没问题，但手机访问的是局域网 IP，不算安全上下文，
 *   getUserMedia 直接被拒。所以真机调试只能走 HTTPS。
 *
 *   走 --https 后，页面和接口是同一个源（都是 https://ip:7895），
 *   /mx/* 依旧由本服务在服务端转发到 http://localhost:8080：
 *   浏览器全程只看到 https，既没有跨域，也不会有“混合内容”拦截。
 *   所以后端不需要改成 HTTPS。
 */

const http = require('http');
const https = require('https');
const fs = require('fs');
const path = require('path');
const os = require('os');
const { execFileSync } = require('child_process');

const ROOT = __dirname;
const ARGV = process.argv.slice(2);
// 端口：命令行里第一个纯数字参数，其次环境变量，最后 5173
const PORT = Number(ARGV.find((a) => /^\d+$/.test(a)) || process.env.PORT || 5173);
// --https：额外在 PORT+1 上开 HTTPS（和 anywhere 的端口习惯保持一致）
const USE_HTTPS = ARGV.includes('--https');

// 后端地址：默认本机 8080，可用环境变量覆盖，例如 BACKEND=http://192.168.1.10:8080
const BACKEND = process.env.BACKEND || 'http://localhost:8080';

const MIME = {
  '.html': 'text/html; charset=utf-8',
  '.js': 'text/javascript; charset=utf-8',
  '.css': 'text/css; charset=utf-8',
  '.json': 'application/json; charset=utf-8',
  '.png': 'image/png',
  '.jpg': 'image/jpeg',
  '.jpeg': 'image/jpeg',
  '.svg': 'image/svg+xml',
  '.ico': 'image/x-icon',
};

function send(res, code, body, headers) {
  res.writeHead(code, headers);
  res.end(body);
}

/** 本机所有局域网 IPv4 */
function lanIps() {
  const list = [];
  Object.values(os.networkInterfaces()).forEach((arr) => {
    (arr || []).forEach((n) => {
      if (n.family === 'IPv4' && !n.internal) list.push(n.address);
    });
  });
  return list;
}

/**
 * 自签证书：首次运行时生成，之后复用；局域网 IP 变了自动重签
 * ------------------------------------------------------------------
 * SAN 里必须带局域网 IP。只写 localhost 的话，手机按 IP 访问拿到的是
 * ERR_CERT_COMMON_NAME_INVALID（证书名称不匹配），有的浏览器连“继续访问”都不给。
 * -days 825 是 iOS 的上限，超过 825 天的证书 iOS 直接拒绝，别改大。
 */
function ensureCert(ips) {
  const dir = path.join(ROOT, '.cert');
  const keyFile = path.join(dir, 'key.pem');
  const certFile = path.join(dir, 'cert.pem');
  const markFile = path.join(dir, 'hosts.txt');

  const marker = ['localhost', '127.0.0.1', ...ips].join(',');
  const cached = fs.existsSync(keyFile) && fs.existsSync(certFile) && fs.existsSync(markFile);
  if (cached && fs.readFileSync(markFile, 'utf8').trim() === marker) {
    return { key: fs.readFileSync(keyFile), cert: fs.readFileSync(certFile) };
  }

  fs.mkdirSync(dir, { recursive: true });
  const san = ['DNS:localhost', 'IP:127.0.0.1', ...ips.map((ip) => `IP:${ip}`)].join(',');
  execFileSync(
    'openssl',
    [
      'req', '-x509', '-newkey', 'rsa:2048', '-nodes', '-sha256', '-days', '825',
      '-keyout', keyFile,
      '-out', certFile,
      '-subj', '/CN=mx-face-dev',
      '-addext', `subjectAltName=${san}`,
    ],
    { stdio: 'ignore' },
  );
  fs.writeFileSync(markFile, marker);
  return { key: fs.readFileSync(keyFile), cert: fs.readFileSync(certFile) };
}

/**
 * 把 /mx/* 转发到后端
 * ------------------------------------------------------------------
 * 这样做是为了让页面和接口同源：浏览器不会报跨域，后端也不用加 CORS 配置。
 * 线上部署时换成 Nginx 的 location /mx/ { proxy_pass ...; } 即可，前端代码不用改。
 */
function proxy(req, res) {
  let target;
  try {
    target = new URL(req.url, BACKEND);
  } catch (err) {
    send(res, 400, 'Bad Request', { 'Content-Type': 'text/plain; charset=utf-8' });
    return;
  }

  const headers = { ...req.headers, host: target.host };
  const upstream = http.request(
    {
      hostname: target.hostname,
      port: target.port || 80,
      path: target.pathname + target.search,
      method: req.method,
      headers,
    },
    (up) => {
      res.writeHead(up.statusCode || 502, up.headers);
      up.pipe(res);
    },
  );

  upstream.on('error', (err) => {
    send(res, 502, `后端未启动或不可达：${err.message}`, {
      'Content-Type': 'text/plain; charset=utf-8',
    });
  });

  // 直接把请求体透传：连拍 8 帧约 300KB，不做缓冲
  req.pipe(upstream);
}

/**
 * 统一请求入口：/mx/* 转发到后端，其余按静态文件返回
 * HTTP 与 HTTPS 两个监听共用这一份逻辑，行为完全一致
 */
function handle(req, res) {
  const urlPath = decodeURIComponent((req.url || '/').split('?')[0]);

  // 后端接口走代理，其余按静态文件处理
  if (urlPath.startsWith('/mx/')) {
    proxy(req, res);
    return;
  }

  let filePath = path.join(ROOT, urlPath === '/' ? '/index.html' : urlPath);

  // 防目录穿越
  if (!filePath.startsWith(ROOT)) {
    send(res, 403, 'Forbidden');
    return;
  }

  fs.stat(filePath, (err, stat) => {
    if (err) {
      send(res, 404, 'Not Found');
      return;
    }
    if (stat.isDirectory()) {
      filePath = path.join(filePath, 'index.html');
    }

    const ext = path.extname(filePath).toLowerCase();

    fs.readFile(filePath, (readErr, data) => {
      if (readErr) {
        send(res, 404, 'Not Found');
        return;
      }
      send(res, 200, data, {
        'Content-Type': MIME[ext] || 'application/octet-stream',
        // 开发服务一律不缓存，避免改了代码刷新不生效
        'Cache-Control': 'no-store, must-revalidate',
        // 显式声明允许同源使用摄像头/麦克风
        // ------------------------------------------------------------
        // Permissions Policy 不声明不等于放开。部分 WebView 容器会把 camera
        // 收成空源列表（即 camera=()），那一层优先于一切：getUserMedia 直接
        // 抛 NotAllowedError，连授权框都不弹，表现和“容器没放开权限桥”一样。
        // 顶层文档的 policy 由响应头决定，所以这里声明是有效的一层；
        // 但它和外层容器的规则取交集，外围要是已经禁死，这里写再宽也救不回来。
        // 线上部署换成 Nginx 的 add_header，见 README。
        'Permissions-Policy': 'camera=(self), microphone=(self)',
      });
    });
  });
}

const IPS = lanIps();
let cert = null;
if (USE_HTTPS) {
  try {
    cert = ensureCert(IPS);
  } catch (err) {
    console.error('');
    console.error('  HTTPS 证书生成失败：' + err.message);
    console.error('  请确认系统里有 openssl（macOS 自带），或去掉 --https 改用 http 调试');
    console.error('');
    process.exit(1);
  }
}

function printBanner() {
  console.log('');
  console.log('  人脸打卡 · 本地服务已启动');
  console.log(`  后端：${BACKEND}（/mx/* 自动代理）`);
  console.log(`  本机：http://localhost:${PORT}`);
  if (USE_HTTPS) {
    console.log(`  HTTPS：https://localhost:${PORT + 1}`);
    IPS.forEach((ip) => console.log(`  手机：https://${ip}:${PORT + 1}   ← 用这个打开`));
    console.log('');
    console.log('  证书是本地自签的，手机首次打开会提示“不是私密连接”，');
    console.log('  点“高级 → 继续访问”即可，该会话内不再重复提示。');
  } else {
    IPS.forEach((ip) => console.log(`  局域网：http://${ip}:${PORT}   ← 手机打开无法调用摄像头`));
    console.log('');
    console.log('  手机真机调试必须走 HTTPS，加 --https 参数即可：');
    console.log(`    node dev-server.js ${PORT} --https`);
  }
  console.log('');
}

/** 两个监听都起来之后再打横幅，避免和启动日志混在一起 */
function listen(server, port) {
  return new Promise((resolve) => server.listen(port, '0.0.0.0', resolve));
}

Promise.all([
  listen(http.createServer(handle), PORT),
  ...(USE_HTTPS ? [listen(https.createServer(cert, handle), PORT + 1)] : []),
]).then(() => printBanner());
