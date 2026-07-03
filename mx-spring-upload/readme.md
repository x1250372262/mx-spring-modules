# mx-spring-upload

文件上传模块，支持多种存储后端，统一上传接口。

## 功能

- **多后端支持**：本地存储、MinIO、七牛云、腾讯云 COS、阿里云 OSS
- **统一 API**：通过 `UploadService` 统一调用，切换后端只需改配置
- **文件类型限制**：可配置允许上传的 Content-Type
- **文件大小限制**：可配置最大上传文件大小
- **缩略图生成**：支持按宽高和质量生成缩略图
- **去重存储**：基于文件 Hash 的 MD5 去重，同名文件不重复存储
- **自定义适配器**：实现 `AbstractUploadAdapter` 即可扩展
- **内置控制器**：`POST /mx/upload/push` 上传，`GET /mx/upload/show/**` 本地文件访问

## 依赖

```xml

<dependency>
    <groupId>com.mx.srping</groupId>
    <artifactId>mx-spring-upload</artifactId>
    <version>1.0.0</version>
</dependency>
```

## 配置

```yaml
mx:
  upload:
    max-size: 10485760            # 最大文件大小（字节），默认 10M
    content-type: image|video     # 允许的 contentType，| 分割，空 = 不限制
    show-url: http://localhost:8080  # 文件访问展示 URL
    show-url-type: statics        # statics / dynamic
    prefix: myapp                 # 文件访问前缀，除 local 外参与存储路径
    type: local                   # 适配器：local / minio / qiniu / tx / ali
    json-file-path: /data/upload/records.json  # 上传记录（去重），空 = 不去重
    create-thumb: true            # 是否生成缩略图
    thumb-width: 200              # 缩略图宽，0 不生成
    thumb-height: 200             # 缩略图高，0 不生成
    thumb-quality: 0.7            # 缩略图清晰度

    # 本地存储
    local:
      file-storage-path: /data/upload

    # MinIO
    minio:
      access-key: your_access_key
      secret-key: your_secret_key
      bucket: my-bucket

    # 七牛云
    qiniu:
      access-key: your_access_key
      secret-key: your_secret_key
      bucket: my-bucket
      region: z0

    # 腾讯云 COS
    tx:
      secret-id: your_secret_id
      secret-key: your_secret_key
      bucket: my-bucket-1234567890
      region: ap-guangzhou

    # 阿里云 OSS
    ali:
      access-key-id: your_access_key_id
      access-key-secret: your_access_key_secret
      endpoint: oss-cn-hangzhou.aliyuncs.com
      bucket: my-bucket
```

## 使用示例

### 文件上传

```java
@Autowired
private UploadService uploadService;

@PostMapping("/upload")
public MxResult upload(@RequestParam("file") MultipartFile file) throws Exception {
    File tempFile = File.createTempFile("upload_", file.getOriginalFilename());
    file.transferTo(tempFile);
    MxResult result = uploadService.upload(tempFile);
    tempFile.delete();
    return result;
}
```

### 获取本地文件

```java
File file = uploadService.getLocalFile("image", "avatar", "2026", "06", "30", "abc123", "png");
```

### 自定义上传适配器

```java
public class MyUploadAdapter extends AbstractUploadAdapter {
    @Override
    public MxResult upload(File file) throws Exception {
        // 自定义上传逻辑
    }
}
```

配置中指定：`mx.upload.type = com.example.MyUploadAdapter`

## 包结构

```
com.mx.spring.upload
├── UploadAutoConfiguration.java  # 自动配置
├── UploadConfig.java             # 配置属性
├── UploadService.java            # 上传服务
├── adapter/
│   ├── IUploadAdapter.java       # 适配器接口
│   └── impl/                     # LocalUploadAdapter, MinioUploadAdapter,
│                                   QiNiuUploadAdapter, TxUploadAdapter,
│                                   AliUploadAdapter
├── bean/                         # FileInfo, Upload
├── code/                         # UploadCode 错误码
├── enums/                        # AdapterEnum, ShowUrlTypeEnum
└── web/controller/               # UploadController
```
