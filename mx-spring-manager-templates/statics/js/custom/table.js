class Table {
    constructor() {
        //表格dom
        this._dom = $("#tableAjaxId");
        //搜索表单dom
        this._searchDom = $("#searchForm");
        //搜索按钮
        this._searchButton = $("#searchButton");
        //重置查询按钮
        this._resetButton = $("#resetButton");
        //添加保存按钮dom
        this._submitDom = $("#submit");
        //添加按钮dom
        this._createDom = $(".creates");
        //导出按钮dom
        this._exportDom = $("#exportFile");
        //添加弹窗id
        this._formDivDom = $("#commonDiv");
        //添加弹窗form id
        this._formDom = $("#commonForm");
        //数据 和 list接口地址二选一 优先接口地址
        this._data = [];
        //list接口地址
        this._listUrl = "";
        //添加接口地址
        this._createUrl = "";
        //修改接口地址
        this._updateUrl = "";
        //详情接口地址
        this._detailUrl = "";
        //删除接口地址
        this._deleteUrl = "";
        //状态接口地址
        this._statusUrl = "";
        //导出接口地址
        this._exportUrl = "";
        //是否需要token
        this._isToken = true;
        //token失败的回调方法
        this._tokenCallBack = null;
        //自定义校验
        this._customValidate = null;
        //请求方式
        this._method = REQUEST_METHOD.GET;
        //请求头
        this._headers = {};
        //当前行的唯一 ID 字段
        this._idField = "id";
        //用于唯一标识行（通常同 idField）
        this._uniqueId = "id";
        //树节点显示的文本字段（决定图标位置）
        this._treeShowField = "text";
        //父节点的 ID 字段
        this._parentIdField = "parentId";
        //父节点的默认值
        this._rootParentId = "";
        // 设置为 false 禁用 AJAX 数据缓存， 默认为true
        this._cache = false;
        //表格显示条纹，默认为false
        this._striped = true;
        // 是否显示所有的列
        this._showColumns = false;
        // 是否显示刷新按钮
        this._showRefresh = false;
        // 是否显示详细视图和列表视图的切换按钮(clickToSelect同时设置为true时点击会报错)
        this._showToggle = false;
        // 在表格底部显示分页组件，默认false
        this._pagination = true;
        // 设置页面可以显示的数据条数
        this._pageList = [15, 30, 50, 150, 300];
        // 页面数据条数
        this._pageSize = 15;
        // 首页页码
        this._pageNumber = 1;
        // 设置为服务器端分页
        this._sidePagination = Table.PageType.SERVER;
        //显示的列
        this._columns = [];
        //查询参数函数
        this._queryParams = null;
        //加载服务器数据之前的处理程序，可以用来格式化数据。
        this._responseHandler = null;
        // 远程数据加载成功时函数
        this._onLoadSuccess = null;
        //远程数据加载失败时函数
        this._onLoadError = null;
        //当切换列的时候触发。
        this._onColumnSwitch = null;
        //是否初始化表格
        this.isInitTable = false;
    }

    static PageType = {
        CLIENT: "client",
        SERVER: "server"
    };

    static builder() {
        return new Table();
    }

    dom(dom) {
        this._dom = dom;
        return this;
    }

    getDom() {
        return this._dom;
    }

    searchDom(searchDom) {
        this._searchDom = searchDom;
        return this;
    }

    getSearchDom() {
        return this._searchDom;
    }

    searchButton(searchButton) {
        this._searchButton = searchButton;
        return this;
    }

    getSearchButton() {
        return this._searchButton;
    }

    resetButton(resetButton) {
        this._resetButton = resetButton;
        return this;
    }

    getResetButton() {
        return this._resetButton;
    }

    submitDom(submitDom) {
        this._submitDom = submitDom;
        return this;
    }

    getSubmitDom() {
        return this._submitDom;
    }

    createDom(createDom) {
        this._createDom = createDom;
        return this;
    }

    getCreateDom() {
        return this._createDom;
    }

    exportDom(exportDom) {
        this._exportDom = exportDom;
        return this;
    }

    getExportDom() {
        return this._exportDom;
    }

    formDiv(formDiv) {
        this._formDivDom = formDiv;
        return this;
    }

    getFormDiv() {
        return this._formDivDom;
    }

    form(form) {
        this._formDom = form;
        return this;
    }

    getForm() {
        return this._formDom;
    }

    data(data) {
        this._data = data;
        return this;
    }

    getData() {
        return this._data;
    }

    listUrl(listUrl) {
        this._listUrl = listUrl;
        return this;
    }

    getListUrl() {
        return this._listUrl;
    }

    createUrl(createUrl) {
        this._createUrl = createUrl;
        return this;
    }

    getCreateUrl() {
        return this._createUrl;
    }

    updateUrl(updateUrl) {
        this._updateUrl = updateUrl;
        return this;
    }

    getUpdateUrl() {
        return this._updateUrl;
    }


    detailUrl(detailUrl) {
        this._detailUrl = detailUrl;
        return this;
    }

    getDetailUrl() {
        return this._detailUrl;
    }

    deleteUrl(deleteUrl) {
        this._deleteUrl = deleteUrl;
        return this;
    }

    getDeleteUrl() {
        return this._deleteUrl;
    }

    statusUrl(statusUrl) {
        this._statusUrl = statusUrl;
        return this;
    }

    getStatusUrl() {
        return this._statusUrl;
    }

    exportUrl(exportUrl) {
        this._exportUrl = exportUrl;
        return this;
    }

    getExportUrl() {
        return this._exportUrl;
    }

    isToken(isToken) {
        this._isToken = isToken;
        return this;
    }

    getIsToken() {
        return this._isToken;
    }

    tokenCallBack(tokenCallBack) {
        this._tokenCallBack = tokenCallBack;
        return this;
    }

    getTokenCallBack() {
        return this._tokenCallBack;
    }

    customValidate(customValidate) {
        this._customValidate = customValidate;
        return this;
    }

    getCustomValidate() {
        return this._customValidate;
    }

    method(method) {
        this._method = method;
        return this;
    }

    getMethod() {
        return this._method;
    }

    headers(headers) {
        this._headers = headers;
        return this;
    }

    getHeaders() {
        return this._headers;
    }

    cache(cache) {
        this._cache = cache;
        return this;
    }

    getCache() {
        return this._cache;
    }


    idField(idField) {
        this._idField = idField;
        return this;
    }

    getIdField() {
        return this._idField;
    }

    uniqueId(uniqueId) {
        this._uniqueId = uniqueId;
        return this;
    }

    getUniqueId() {
        return this._uniqueId;
    }

    treeShowField(treeShowField) {
        this._treeShowField = treeShowField;
        return this;
    }

    getTreeShowField() {
        return this._treeShowField;
    }

    parentIdField(parentIdField) {
        this._parentIdField = parentIdField;
        return this;
    }

    getParentIdField() {
        return this._parentIdField;
    }

    rootParentId(rootParentId) {
        this._rootParentId = rootParentId;
        return this;
    }

    getRootParentId() {
        return this._rootParentId;
    }

    striped(striped) {
        this._striped = striped;
        return this;
    }

    getStriped() {
        return this._striped;
    }

    showColumns(showColumns) {
        this._showColumns = showColumns;
        return this;
    }

    getShowColumns() {
        return this._showColumns;
    }

    showRefresh(showRefresh) {
        this._showRefresh = showRefresh;
        return this;
    }

    getShowRefresh() {
        return this._showRefresh;
    }

    showToggle(showToggle) {
        this._showToggle = showToggle;
        return this;
    }

    getShowToggle() {
        return this._showToggle;
    }


    pagination(pagination) {
        this._pagination = pagination;
        return this;
    }

    getPagination() {
        return this._pagination;
    }

    pageList(pageList) {
        this._pageList = pageList;
        return this;
    }

    getPageList() {
        return this._pageList;
    }

    pageSize(pageSize) {
        this._pageSize = pageSize;
        return this;
    }

    getPageSize() {
        return this._pageSize;
    }

    pageNumber(pageNumber) {
        this._pageNumber = pageNumber;
        return this;
    }

    getPageNumber() {
        return this._pageNumber;
    }

    sidePagination(sidePagination) {
        this._sidePagination = sidePagination;
        return this;
    }

    getSidePagination() {
        return this._sidePagination;
    }

    columns(columns) {
        this._columns = columns;
        return this;
    }

    getColumns() {
        return this._columns;
    }

    queryParams(queryParams) {
        this._queryParams = queryParams;
        return this;
    }

    getQueryParams() {
        return this._queryParams;
    }

    responseHandler(responseHandler) {
        this._responseHandler = responseHandler;
        return this;
    }

    getResponseHandler() {
        return this._responseHandler;
    }

    onLoadSuccess(onLoadSuccess) {
        this._onLoadSuccess = onLoadSuccess;
        return this;
    }

    getOnLoadSuccess() {
        return this._onLoadSuccess;
    }

    onLoadError(onLoadError) {
        this._onLoadError = onLoadError;
        return this;
    }

    getOnLoadError() {
        return this._onLoadError;
    }

    onColumnSwitch(onColumnSwitch) {
        this._onColumnSwitch = onColumnSwitch;
        return this;
    }

    getOnColumnSwitch() {
        return this._onColumnSwitch;
    }

    init() {
        let tableThis = this;
        let tableDom = tableThis.getDom();
        let headers = tableThis.getHeaders();
        headers["X-Requested-With"] = "XMLHttpRequest";
        if (tableThis.getIsToken()) {
            if (!parent.Token.expires()) {
                let tokenCallBack = tableThis.getTokenCallBack();
                if (tokenCallBack != null) {
                    tokenCallBack();
                } else {
                    window.parent.tsLogin();
                    setTimeout(function () {
                        window.location.href = LOGIN_VIEW;
                    }, 1000)
                    return false;
                }
            } else {
                headers[parent.HEADER_PARAM_NAME] = parent.Token.get();
            }
        }
        let col = tableThis.getColumns();
        if (col.length === 0) {
            col = columns;
        }
        tableDom.bootstrapTable({
            data: tableThis.getData(),
            url: tableThis.getListUrl(),
            method: tableThis.getMethod(),
            idField: tableThis.getIdField(),
            uniqueId: tableThis.getUniqueId(),
            treeShowField: tableThis.getTreeShowField(),
            parentIdField: tableThis.getParentIdField(),
            rootParentId:tableThis.getRootParentId(),
            cache: tableThis.getCache(),
            striped: tableThis.getStriped(),
            showColumns: tableThis.getShowColumns(),
            showRefresh: tableThis.getShowRefresh(),
            showToggle: tableThis.getShowToggle(),
            pagination: tableThis.getPagination(),
            pageList: tableThis.getPageList(),
            pageSize: tableThis.getPageSize(),
            pageNumber: tableThis.getPageNumber(),
            sidePagination: tableThis.getSidePagination(),
            // 按钮的类
            buttonsClass: 'default',
            // 类名前缀
            buttonsPrefix: 'btn',
            // 图标前缀
            iconsPrefix: 'mdi',
            // 图标大小
            iconSize: 'mini',
            // 图标的设置
            icons: {
                paginationSwitchDown: 'mdi-door-closed',
                paginationSwitchUp: 'mdi-door-open',
                refresh: 'mdi-refresh',
                toggleOff: 'mdi-toggle-switch-off',
                toggleOn: 'mdi-toggle-switch',
                columns: 'mdi-table-column-remove',
                detailOpen: 'mdi-plus',
                detailClose: 'mdi-minus',
                fullscreen: 'mdi-monitor-screenshot',
                search: 'mdi-table-search',
                clearSearch: 'mdi-trash-can-outline'
            },
            columns: col,
            ajaxOptions: {
                headers: headers
            },
            queryParams: function (params) {
                // 请求服务器数据时发送的参数，可以在这里添加额外的查询参数，返回false则终止请求
                let queryParamsFunc = tableThis.getQueryParams();
                if (queryParamsFunc !== undefined && queryParamsFunc !== null) {
                    queryParamsFunc(params);
                } else {
                    let queryParams = {};
                    let searchDom = tableThis.getSearchDom();
                    searchDom.find('[name]').each(function () {
                        let value = $(this).val();
                        if ($.trim(value)) {
                            if ($(this).hasClass("dates") || $(this).hasClass("times")) {
                                if ($(this).hasClass("end")) {
                                    value = value + " 23:59:59";
                                }
                                value = new Date(value.replace(/-/g, "/")).getTime();
                            }
                            queryParams[$(this).attr('name')] = value;
                        }
                    });
                    queryParams['pageSize'] = params.limit;   //页面大小
                    queryParams['page'] = (params.offset / params.limit) + 1;   //当前页码
                    queryParams['field'] = params.sort;   //排序的列名
                    queryParams['order'] = params.order;   //排序方式'asc' 'desc'
                    return queryParams;
                }
            },
            responseHandler: function (res, xhr) {
                // console.log(res)
                let responseHandlerFunc = tableThis.getResponseHandler();
                if (responseHandlerFunc !== undefined && responseHandlerFunc !== null) {
                    responseHandlerFunc(res, xhr);
                } else {
                    if (res.code === "M0004") {
                        window.parent.tsLogin();
                        setTimeout(function () {
                            window.location.href = LOGIN_VIEW;
                        }, 1000)
                    } else if (res.code === "00000") {
                        if (!tableThis.isInitTable) {
                            tableThis.#initDetail();
                            tableThis.#initDelete();
                            tableThis.#initSearch();
                            tableThis.#initUpdate();
                            tableThis.#initCreate();
                            tableThis.#initSubmit();
                            tableThis.#initStatus();
                            tableThis.#initExport();
                            tableThis.isInitTable = true;
                        }
                        return {
                            "total": res.data.recordCount,
                            "rows": res.data.resultData
                        }
                    } else {
                        LayerUtil.failMsg(res.msg ? res.msg : "查询失败")
                    }
                }
            },
            onLoadSuccess: function (data, status, xhr) {  //加载成功时执行
                let onLoadSuccessFunc = tableThis.getOnLoadSuccess();
                if (onLoadSuccessFunc !== undefined && onLoadSuccessFunc !== null) {
                    onLoadSuccessFunc(data, status, xhr);
                }
            },
            onLoadError: function () {  //加载失败时执行
                let onLoadErrorFunc = tableThis.getOnLoadError();
                if (onLoadErrorFunc !== undefined && onLoadErrorFunc !== null) {
                    onLoadErrorFunc();
                }
            },
            onColumnSwitch: function (field, checked) {
                let onColumnSwitchFunc = tableThis.getOnColumnSwitch();
                if (onColumnSwitchFunc !== undefined && onColumnSwitchFunc !== null) {
                    onColumnSwitchFunc(field, checked);
                }
            }

        })
        return tableThis;
    }

    //点击详情按钮
    #initDetail() {
        let tableThis = this;
        let tableDom = tableThis.getDom();
        tableDom.on("click", ".detail", function () {
            let id = $(this).attr("dataId");
            let dom = $(this).attr("data-bs-target");
            let detailUrl = $.trim(tableThis.getDetailUrl());
            if (!detailUrl) {
                LayerUtil.failMsg("detailUrl" + " " + "不存在");
                return false;
            }
            detailUrl = detailUrl + "/" + id
            $(dom).find(".modal-title").text("详情");
            Form.clearValues($(dom))
            Request.builder()
                .url(detailUrl)
                .isToken(tableThis.getIsToken())
                .callback(function (e) {
                    if (e.code === "00000") {
                        Form.setValues($(dom), e.data);
                    }
                }).get();
        });
    }

    //点击修改按钮
    #initUpdate() {
        let tableThis = this;
        let tableDom = tableThis.getDom();
        tableDom.on("click", ".edits", function () {
            let id = $(this).attr("dataId");
            let dom = $(this).attr("data-bs-target");
            let updateUrl = $.trim(tableThis.getUpdateUrl());
            if (!updateUrl) {
                LayerUtil.failMsg("updateUrl" + " " + "不存在");
                return false;
            }
            let detailUrl = $.trim(tableThis.getDetailUrl());
            if (!detailUrl) {
                LayerUtil.failMsg("detailUrl" + " " + "不存在");
                return false;
            }
            detailUrl = detailUrl + "/" + id
            updateUrl = updateUrl + "/" + id;
            $(dom).find(".modal-title").text("编辑");
            $(dom).find("form").attr("action", updateUrl);
            Form.clearValues($(dom))
            Request.builder()
                .url(detailUrl)
                .isToken(tableThis.getIsToken())
                .callback(function (e) {
                    if (e.code === "00000") {
                        Form.setValues($(dom), e.data);
                    }
                }).get();
        });

    }

    //点击添加按钮
    #initCreate() {
        let tableThis = this;
        let createDom = tableThis.getCreateDom();
        createDom.on("click", function () {
            let dom = $(this).attr("data-bs-target");
            let url = $.trim(tableThis.getCreateUrl());
            if (!url) {
                LayerUtil.failMsg("createUrl" + " " + "不存在");
                return false;
            }
            $(dom).find(".modal-title").text("添加");
            $(dom).find("form").attr("action", url);
            Form.clearValues($(dom))
        })
    }

    //点击提交按钮
    #initSubmit() {
        let tableThis = this;
        let tableDom = tableThis.getDom();
        let submitDom = tableThis.getSubmitDom();
        let isToken = tableThis.getIsToken();
        let customFunction = tableThis.getCustomValidate();
        let formDiv = tableThis.getFormDiv();
        let formDom = tableThis.getForm();
        submitDom.click(function () {
            let url = $.trim(formDom.attr("action"));
            Validator.builder()
                .dom(formDom)
                .url(url)
                .customValidate(customFunction)
                .isToken(isToken)
                .method(REQUEST_METHOD.POST)
                .submitCallback(function (e) {
                    if (e.code === "00000") {
                        LayerUtil.successMsg(ERROR_MSG.SUCCESS)
                        setTimeout(function () {
                            tableDom.bootstrapTable('refresh');
                            formDiv.find(".btn-close").trigger("click");
                        }, 1000)
                    } else {
                        LayerUtil.failMsg(e.msg || ERROR_MSG.FAIL)
                    }
                }).do()
        });
    }
    //删除弹窗
    #createDeleteModal() {
        // 防止重复创建
        if ($("#tableDeleteConfirmModal").length > 0) {
            return;
        }
        const modalHtml = `
        <div class="modal fade bs-example-modal-lg removeDio" id="tableDeleteConfirmModal" aria-hidden="false" tabindex="-1" role="dialog"
             aria-labelledby="myLargeModalLabel"  data-backdrop="static">
            <div class="modal-dialog modal-lg" role="document">
                <div class="modal-content">
                    <div class="modal-header">
                        <h6 class="modal-title" id="myModalLabel">确认删除</h6>
                        <div class="float-right">
                            <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                        </div>
                    </div>
                    <div class="modal-body">
                        是否确定删除数据?
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-default close-btn" data-bs-dismiss="modal">取消
                        </button>
                        <button type="button" class="btn btn-primary" id="deletes">删除
                        </button>
                    </div>
                </div>
            </div>
        </div>
    `;
        $('body').append(modalHtml);
    }

    //删除
    #initDelete() {
        let tableThis = this;
        let tableDom = tableThis.getDom();

        // 动态创建弹窗（只创建一次）
        this.#createDeleteModal();

        //单个
        tableDom.on("click", ".deletes", function () {
            let id = $(this).attr("dataId");
            $("#deletes").attr("dataId", id);
            $("#tableDeleteConfirmModal").modal("show");
        });

        //总的删除
        $(".deleteAll").click(function () {
            let records = tableDom.bootstrapTable('getSelections');
            if (records.length <= 0) {
                LayerUtil.failMsg("请选择要删除的数据")
                return false;
            }

            $("#deletes").attr("dataId", "");
            $("#tableDeleteConfirmModal").modal("show");
        });
        //删除
       $("#deletes").on("click",function () {
            let id = $(this).attr("dataId");
            let records = tableDom.bootstrapTable('getSelections');
            let ids = [];
            if ($.trim(id)) {
                ids[0] = id;
            } else {
                if (records.length > 0) {
                    for (let i in records) {
                        ids[i] = records[i]["id"];
                    }
                } else {
                    LayerUtil.failMsg("请选择要删除的数据")
                    return false;
                }
            }
            let url = $.trim(tableThis.getDeleteUrl());
            if (!url) {
                LayerUtil.failMsg("deleteUrl不存在" + " " + "不存在");
                return false;
            }
            Request.builder()
                .url(url)
                .data({"ids": ids})
                .isToken(tableThis.getIsToken())
                .callback(function (e) {
                    if (e.code === "00000") {
                        $("#deletes").attr("dataId", "");
                        LayerUtil.successParentMsg("删除成功~");
                        setTimeout(function () {
                            tableDom.bootstrapTable('refresh');
                            $("#tableDeleteConfirmModal").find(".close-btn").trigger("click");
                        }, 1000)
                    } else {
                        LayerUtil.failParentMsg(e.msg != null ? e.msg : "删除失败")
                    }
                }).post();
        });
    }

    //搜索
    #initSearch() {
        let tableThis = this;
        let tableDom = tableThis.getDom();
        let searchDom = tableThis.getSearchDom();
        let searchButtonDom = tableThis.getSearchButton();
        let resetButtonDom = tableThis.getResetButton();
        //搜索事件
        searchButtonDom.click(function () {
            tableDom.bootstrapTable('refresh', {pageNumber: 1});//刷新Table，Bootstrap Table 会自动执行重新查询
        });
        //重置事件
        resetButtonDom.click(function () {
            searchDom.find('[name]').each(function () {
                $(this).val('');
            });
            tableDom.bootstrapTable('refresh', {pageNumber: 1});
        });
    }

    //修改状态
    #initStatus() {
        let tableThis = this;
        let tableDom = tableThis.getDom();
        tableDom.on("click", ".mx_status", function () {
            let id = $(this).attr("dataId");
            let status = $(this).attr("status");
            let lastModifyTime = $(this).attr("lastModifyTime");
            let url = $.trim(tableThis.getStatusUrl());
            if (!url) {
                LayerUtil.failMsg("statusUrl" + " " + "不存在");
                return false;
            }
            url = url + "/" + id;
            Request.builder()
                .url(url)
                .data({"lastModifyTime": lastModifyTime, "status": status})
                .isToken(tableThis.getIsToken())
                .callback(function (e) {
                    if (e.code === "00000") {
                        LayerUtil.successMsg(ERROR_MSG.SUCCESS)
                        setTimeout(function () {
                            tableDom.bootstrapTable('refresh');
                            $(".statusDio").find(".btn-close").trigger("click");
                        }, 1000)
                    } else {
                        LayerUtil.failMsg(e.msg || ERROR_MSG.FAIL)
                    }
                }).post();
        });
    }

    //导出
    #initExport() {
        let tableThis = this;
        let tableDom = tableThis.getDom();
        let exportDom = tableThis.getExportDom();
        let searchDom = tableThis.getSearchDom();
        let exportUrl = tableThis.getExportUrl();
        exportDom.click(function () {
            if (!$.trim(exportUrl)) {
                LayerUtil.failMsg( "exportUrl" + " " + "不存在");
                return false;
            }
            let data = Form.getValues(searchDom);
            let records = tableDom.bootstrapTable('getSelections');
            let ids = [];
            if (records.length > 0) {
                for (let i in records) {
                    ids[i] = records[i]["id"];
                }
            }
            data.ids = ids
            data.export = 1;
            let load = LayerUtil.loading();
            Request.builder()
                .url(exportUrl)
                .data(data)
                .isToken(tableThis.getIsToken())
                .callback(function (e) {
                    layer.close(load);
                    if (e.code === "00000") {
                        LayerUtil.successMsg("文件生成成功，开始下载...");
                        window.location.href = e.data;
                    } else {
                        LayerUtil.failMsg(e.msg ? e.msg : "生成失败");
                    }
                })
                .post();
        })
    }

    //显示更多文字
    static moreText(value) {
        if (value === null || value === undefined) {
            value = "";
        }
        let regex = /(<([^>]+)>)/ig;
        value = value.replace(regex, "");
        let v = value;
        if (value && value.length > 20) {
            value = value.substr(0, 18) + "...";
            return `<span style='cursor:pointer;' class='moreText' dataValue="${v}">${value}</span>`;
        }
        return "<span>" + value + "</span>";
    }

    //默认table选项
    static tableOptionDefault(value, row, index, customFuc) {
        let html = `<a class="btn btn-sm btn-default edits" data-bs-toggle="modal" data-bs-target="#commonDiv" dataId="${row.id}" title="编辑">编辑</a>
                <a class="btn btn-sm btn-default deletes" dataId="${row.id}"  title="删除">删除</a>`
        if (customFuc !== undefined && customFuc !== null) {
            html += customFuc(value, row, index);
        }
        return html;
    }

    //初始化图片
    static initPic(value) {
        if (value !== undefined && value != null && value !== '') {
            return '<img class="smallpic" src="' + value + '" style="height:50px;width: 100px;">';
        }
        return '<img class="smallpic" src="/statics/images/no_image.gif" style="height:50px;width: 100px;">';
    }

    //初始化文件
    static initFile(value) {
        return `<button class="btn btn-primary btn-w-md fileYL" fileUrl="${value}" type="button">预览文件</button>`;
    }

    //初始化状态
    static initSwitch(value, checkedValue, status, row) {
        let isChecked = "";
        let statusTemp;
        if (value === checkedValue) {
            statusTemp = status;
            isChecked = 'checked="checked"';
        } else {
            statusTemp = checkedValue
        }
        return '<div class="form-switch">' +
            '<input type="checkbox" role="switch" lastModifyTime="' + row.lastModifyTime + '" ' +
            'dataId="' + row.id + '" status="' + statusTemp + '" class="mx_status form-check-input" ' + isChecked + ' />' +
            '<label class="form-check-label " style="cursor: pointer;"></label>' +
            '</div>';
    }

    //底部统计函数
    static censusFooter(index, value) {
        let footer = $(".table-responsive").children(".bootstrap-table").children(".fixed-table-container").children(".fixed-table-footer");
        let ths = footer.children("table").children("thead").children("tr").find("th");
        $(ths).eq(index).children(".th-inner").html(value);
    }
}

$(function () {
    $(document).on("click", ".moreText", function () {
        let dataValue = $(this).attr("dataValue");
        if (dataValue != null && dataValue !== '' && dataValue !== undefined) {
            // 创建带样式的容器
            const contentHtml = `<div style="
            padding: 15px;
            word-wrap: break-word;
            word-break: break-all;
            white-space: pre-wrap;
            line-height: 1.6;
            max-height: 180px;
            overflow-y: auto;
        ">${dataValue}</div>`;
            const isMobile = /iPhone|iPod|Android|ios|iOS|iPad|BlackBerry|WebOS|Symbian|Windows Phone|Phone/i.test(navigator.userAgent);
            layer.open({
                type: 1,
                skin: 'layui-layer-rim',
                area: isMobile ? ['100%', '240px'] : ['420px', '240px'],
                content: contentHtml, // 关键：用 HTML 容器包裹
                title: false, // 可选：去掉标题栏更干净
                shadeClose: true // 点击遮罩关闭
            });
        }
    });

    /**
     * 点击图片 可以放大
     */
    $(document).on("click", ".smallpic", function () {

        let src = $(this).attr("src");
        if (src === null || src === '' || src === undefined) {
            src = "/statics/images/no_image.gif";
        }
        // 防止重复创建
        if ($("#tablePicModal").length <= 0) {
            const modalHtml = `
            <div class="modal fade text-center picbig" id="tablePicModal">
                <div class="modal-dialog modal-xl" style="display: inline-block; width: auto;">
                    <!--        <div class="modal-content">-->
                    <!--        </div>-->
                    <div class="modal-header">
                        <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                    </div>
                    <div class="modal-content">
                        <img id="showImage" src="">
                    </div>
                </div>
            </div>
         `;
            $('body').append(modalHtml);
        }
        $("#tablePicModal").find("img").attr("src",src);
        $("#tablePicModal").modal("show");
    });


    /**
     * 预览文件
     */
    $(document).on("click", ".fileYL", function () {
        let fileUrl = $(this).attr("fileUrl");
        if (fileUrl != null && fileUrl !== '' && fileUrl !== undefined) {
            LayerUtil.preview(fileUrl);
        }
    });
});




