// ========================
// 多文件上传管理模块
// ========================

// 全局（模块级）存储已上传文件的 URL 集合，用于重复检查
var uploadedFileUrls = new Set();

$(function () {
    // 上传触发按钮点击事件
    $('#uploadTriggerBtn').click(function () {
        $('#fileInput').trigger("click");
    });

    // 文件选择事件
    $('#fileInput').change(function () {
        var fileInput = this;
        var file = fileInput.files[0];

        if (!file) return;

        // 显示加载状态
        var index = LayerUtil.loading("上传中...");

        var formData = new FormData();
        formData.append('file', file);

        $.ajax({
            type: 'POST',
            url: UPLOAD_FILE, // 使用全局变量 UPLOAD_FILE
            data: formData,
            headers: { "X-Requested-With": "XMLHttpRequest" },
            cache: false,
            processData: false,
            contentType: false,
            dataType: "json",
            success: function (response) {
                layer.close(index);
                if (response.code === "00000") {
                    var fileUrl = response.data.url || response.data.path;

                    // 检查文件是否重复
                    if (uploadedFileUrls.has(fileUrl)) {
                        LayerUtil.failMsg("该文件已存在，请不要重复上传");
                        $(fileInput).val('');
                        return;
                    }

                    // 添加上传成功的文件项
                    addFileItem(file.name, fileUrl);
                    uploadedFileUrls.add(fileUrl); // 添加到已上传集合

                    // 更新隐藏的 fileList 字段
                    updateFileListInput();

                    LayerUtil.successMsg("上传成功");
                    // 清空文件选择，以便再次选择相同文件
                    $(fileInput).val('');
                } else {
                    LayerUtil.failMsg(response.msg || "上传失败");
                }
            },
            error: function () {
                layer.close(index);
                LayerUtil.failMsg("上传失败，请检查网络连接");
            }
        });
    });

    // 删除文件项（事件委托）
    $(document).on('click', '.delete-file-btn', function () {
        var fileUrl = $(this).siblings('.preview-file-btn').data('url');
        uploadedFileUrls.delete(fileUrl); // 从集合中移除
        $(this).closest('.file-item').remove();
        updateFileListInput();
    });

    // 预览文件（事件委托）
    $(document).on('click', '.preview-file-btn', function () {
        var fileUrl = $(this).data('url');
        if (fileUrl) {
            LayerUtil.preview(fileUrl);
        }
    });
});

// 添加上传成功的文件项
function addFileItem(fileName, fileUrl) {
    var fileId = 'file_' + Date.now() + '_' + Math.random().toString(36).substr(2, 9);

    var fileItem = `
    <div class="file-item mb-2 p-2 border rounded d-flex align-items-center justify-content-between" id="${fileId}">
        <div class="file-info d-flex align-items-center flex-grow-1">
            <span class="file-name text-truncate" title="${fileName}">${fileName}</span>
        </div>
        <div class="file-actions d-flex gap-2">
            <button type="button" class="btn btn-danger btn-sm delete-file-btn" data-filename="${fileName}">删除</button>
            <button type="button" class="btn btn-primary btn-sm preview-file-btn" data-url="${fileUrl}">预览</button>
        </div>
    </div>`;

    $('#uploadedFilesContainer').append(fileItem);
}

// 收集所有文件信息，生成 JSON 数组
function getAllFileInfo() {
    var fileList = [];
    $('.file-item').each(function () {
        var fileName = $(this).find('.file-name').text().trim();
        var fileUrl = $(this).find('.preview-file-btn').data('url');
        if (fileName && fileUrl) {
            fileList.push({
                File_Name: fileName,
                File_Url: fileUrl
            });
        }
    });
    return fileList;
}

// 创建或更新隐藏的 fileList 输入框
function updateFileListInput() {
    var fileList = getAllFileInfo();
    var jsonStr = JSON.stringify(fileList);

    var $fileListInput = $('input[name="fileList"]');
    if ($fileListInput.length === 0) {
        $fileListInput = $('<input type="hidden" name="fileList">');
        $('#commonForm').append($fileListInput);
    }
    $fileListInput.val(jsonStr);
}

// 重置上传列表
function resetFileList() {
    $('#uploadedFilesContainer').empty();
    $('input[name="fileList"]').val('[]');
    uploadedFileUrls.clear(); // 同步清空已上传记录
}

// 编辑时设置已有文件（推荐使用 echoFileList 替代）
function setExistingFiles(files) {
    resetFileList();
    if (files && files.length > 0) {
        files.forEach(function (file) {
            if (file.File_Name && file.File_Url) {
                addFileItem(file.File_Name, file.File_Url);
                uploadedFileUrls.add(file.File_Url);
            }
        });
        updateFileListInput();
    }
}

/**
 * 回显已上传的文件列表
 * @param {string|Array} fileListData - 可以是 JSON 字符串或解析后的数组对象
 */
function echoFileList(fileListData) {
    $('#uploadedFilesContainer').empty();
    uploadedFileUrls.clear(); // 清空当前已上传记录
    if(!fileListData){
        return;
    }

    var fileArray = [];
    if (typeof fileListData === 'string') {
        try {
            fileArray = JSON.parse(fileListData) || [];
        } catch (e) {
            console.error('解析 fileList JSON 失败:', e);
            LayerUtil.failMsg('文件列表数据格式错误');
            return;
        }
    } else if (Array.isArray(fileListData)) {
        fileArray = fileListData;
    } else {
        console.error('fileListData 必须是 JSON 字符串或数组');
        return;
    }

    if (!fileArray || fileArray.length === 0) {
        updateFileListInput();
        return;
    }

    fileArray.forEach(function (item, index) {
        if (item && item.File_Name && item.File_Url) {
            addFileItem(item.File_Name, item.File_Url);
            uploadedFileUrls.add(item.File_Url); // 加入去重集合
        } else {
            console.warn('第 ' + (index + 1) + ' 个文件数据不完整:', item);
        }
    });

    updateFileListInput();
}