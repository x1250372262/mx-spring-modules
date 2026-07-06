var MMP = function () {

    return {
        create: function (createBtnFunc,deleteBtnFunc) {
            CREATE_BTN_FUNCTION = createBtnFunc;
            DELETE_BTN_FUNCTION = deleteBtnFunc;
        },
        getValues:function(dom){
            var data = [];
            $(dom).each(function () {
                var d = Form.getValues($(this));
                data.push(d);
            })
            return JSON.stringify(data);
        },
        setValues:function(dom="rowValueDom",data){
            if(!$.trim(TEMPLATE_HTML)){
                TEMPLATE_HTML = $("#rowTemplate").html();
            }
            if(data){
                var dataJson = JSON.parse(data);
                $.each(dataJson,function(index,item){
                    var html = TEMPLATE_HTML;
                    html = html.replace("rowValueUpdate","rowValueUpdate"+index)
                    $("#rowTemplate").append(html);
                    Form.setValues($(".rowValueUpdate"+index+""),item);
                });

            }
        },
        clearValues:function(){
            if(!$.trim(TEMPLATE_HTML)){
                TEMPLATE_HTML = $("#rowTemplate").html();
            }
            $("#rowTemplate").html("");
        },
        addTag:function(){
            $("#rowTemplate").append(TEMPLATE_HTML);
        }
    };

}();

var  CREATE_BTN_FUNCTION = null;
var  DELETE_BTN_FUNCTION = null;
var  TEMPLATE_HTML = "";
$(function(){

    $(document).on("click","#newRow",function(){
        if(CREATE_BTN_FUNCTION != null){
            CREATE_BTN_FUNCTION();
        }else{
            if(!$.trim(TEMPLATE_HTML)){
                TEMPLATE_HTML = $("#rowTemplate").html();
            }

            // 创建一个临时 DOM 容器来解析模板
            const $temp = $(TEMPLATE_HTML);

            // 获取当前已有的最大索引
            let maxIndex = -1;
            $('.rowValueDom').each(function () {
                const className = this.className;
                const match = className.match(/rowValueUpdate(\d+)/);
                if (match) {
                    const index = parseInt(match[1], 10);
                    if (index > maxIndex) maxIndex = index;
                }
            });

            // 新的索引
            const newIndex = maxIndex + 1;

            // 找到模板中的 .rowValueDom 元素并修改 class
            $temp.filter('.rowValueDom, .rowValueDom *').each(function () {
                const $this = $(this);
                if ($this.hasClass('rowValueDom')) {
                    // 移除旧的 rowValueUpdateX 类，添加新的
                    $this.removeClass((index, className) => {
                        return (className.match(/rowValueUpdate\d+/g) || []).join(' ');
                    }).addClass(`rowValueUpdate${newIndex}`);
                }
            });

            // 追加新行
            $("#rowTemplate").append($temp);
        }
    })

    $(document).on("click",".deleteRow",function(){
        if(DELETE_BTN_FUNCTION != null){
            DELETE_BTN_FUNCTION();
        }else{
            $(this).parent().parent().remove();
        }
    })
})