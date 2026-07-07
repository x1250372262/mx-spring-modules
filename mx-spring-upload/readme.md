# mx-spring-upload

多后端文件上传模块，统一 API，切换后端只需改配置。

## 功能

- 统一上传/下载/删除接口
- 支持本地存储
- 支持 MinIO
- 支持七牛云 Kodo
- 支持腾讯云 COS
- 支持阿里云 OSS
- 缩略图生成
- 文件去重（JSON 存储）

## 依赖

```xml
<dependency>
    <groupId>com.mx.modules</groupId>
    <artifactId>mx-spring-upload</artifactId>
    <version>1.0.0</version>
</dependency>
```

## 配置

```yaml
mx:
  upload:
    max-size: 10485760            # 最大文件大小（字节）
    show-url: http://localhost:8080
    prefix: file                  # 文件路径前缀
    type: local                   # local / minio / qiniu / tx / ali
    create-thumb: false           # 是否生成缩略图
    thumb-width: 200
    thumb-height: 200
    thumb-quality: 0.7
    local:
      file-storage-path: ./upload/
    minio:
      access-key: xxx
      secret-key: xxx
      bucket: my-bucket
      endpoint: http://localhost:9000
    qiniu:
      access-key: xxx
      secret-key: xxx
      bucket: my-bucket
      region: z0
    tx:
      secret-id: xxx
      secret-key: xxx
      bucket: my-bucket
      region: ap-guangzhou
    ali:
      access-key-id: xxx
      access-key-secret: xxx
      endpoint: oss-cn-hangzhou.aliyuncs.com
      bucket: my-bucket
```
