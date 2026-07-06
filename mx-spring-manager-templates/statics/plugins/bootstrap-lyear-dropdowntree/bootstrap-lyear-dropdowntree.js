/**
 * 下拉树形选择(可多选) - 增强版
 * 支持：默认展开、节点图标、父节点禁选、多选不下拉关闭
 */
;(function($, window, document, undefined) {

    var lyearDropdownTree = function(ele, opt) {
        this.$element = ele;
        this.defaults = {
            multiSelect: true,           // 是否多选
            data: [],                    // 数据 [{id, title, icon?, children?}]
            jsonStr: ',',                // 分隔符
            selectedData: [],            // 初始化选中的ID
            relationParent: true,        // 父关联子
            relationChildren: true,      // 子关联父
            checkHandler: null,          // 回调
            defaultExpand: false,        // 默认是否展开所有节点
            selectableParent: true,      // 父节点是否可被选中（false 则只能选叶子）
            leafOnly: false,         // 兼容旧命名（可选）
            defaultIcon: 'mdi-file-outline' // 全局默认图标
        };
        this.configs = $.extend({}, this.defaults, opt);

        // 检测 Bootstrap 版本
        if (typeof bootstrap !== 'undefined' && bootstrap.Tooltip && bootstrap.Tooltip.VERSION) {
            if (/^5\./.test(bootstrap.Tooltip.VERSION)) {
                this.bsVersion = "5";
            } else if (/^4\./.test(bootstrap.Tooltip.VERSION)) {
                this.bsVersion = "4";
            } else {
                this.bsVersion = "3";
            }
        } else {
            this.bsVersion = "3";
        }

        // 渲染数据（递归）
        this.renderData = function(data, $ul, isExpanded) {
            for (var i = 0; i < data.length; i++) {
                var item = data[i];
                var hasChildren = item.children && item.children.length > 0;
                var isSelectable = this.configs.selectableParent || !hasChildren;
                var iconClass = item.icon || this.configs.defaultIcon;

                var liHtml = '<li data-id="' + item.id + '" ' + (!isSelectable ? 'data-unselectable="true"' : '') + '>';
                liHtml += '<i class="mdi ' + (this.configs.multiSelect ? 'checkbox-box' : 'radio-box') + '" aria-hidden="true"></i>';

                if (this.bsVersion == 3) {
                    liHtml += '<a href="#!" data-id="' + item.id + '">';
                } else {
                    liHtml += '<a href="#!" class="dropdown-item" data-id="' + item.id + '">';
                }

                liHtml += '<i class="mdi ' + iconClass + ' me-1"></i>' + item.title + '</a>';

                if (hasChildren) {
                    var childIsExpanded = this.configs.defaultExpand;
                    liHtml += '<span class="arrow"><i class="mdi ' + (childIsExpanded ? 'mdi-menu-down' : 'mdi-menu-right') + '" aria-hidden="true"></i></span>';
                    liHtml += '<ul style="display:' + (childIsExpanded ? 'block' : 'none') + '"></ul>';
                }

                liHtml += '</li>';
                $ul.append(liHtml);

                if (hasChildren) {
                    this.renderData(item.children, $ul.find('li[data-id="' + item.id + '"] > ul').first(), childIsExpanded);
                }
            }
        };
    };

    lyearDropdownTree.prototype = {
        init: function() {
            var $this = this;
            this.$element.each(function() {
                $this.createDropdownTree($(this));
                $this.setSelectedItem($this.configs.selectedData);
            });
            return this;
        },

        createDropdownTree: function($dropdownTree) {
            var $this = this;
            var configs = this.configs;

            // 创建下拉结构
            $dropdownTree.append('<ul class="dropdown-menu"></ul><i class="mdi mdi-menu-down lyear-cert"></i>');
            this.renderData(configs.data, $dropdownTree.find("ul").first());

            // 阻止点击内部关闭下拉（关键！）
            $dropdownTree.on("click", ".dropdown-menu", function(e) {
                e.stopPropagation(); // 阻止冒泡到 document，避免 Bootstrap 自动 hide
            });

            // 展开/折叠
            $dropdownTree.on("click", ".arrow", function(e) {
                e.stopPropagation();
                var $arrow = $(this);
                var $li = $arrow.closest('li');
                var $ul = $li.find('> ul');
                var $icon = $arrow.find('i');

                if ($ul.is(":visible")) {
                    $ul.hide();
                    $icon.removeClass('mdi-menu-down').addClass('mdi-menu-right');
                } else {
                    $ul.show();
                    $icon.removeClass('mdi-menu-right').addClass('mdi-menu-down');
                }
            });

            // 多选逻辑
            $dropdownTree.on('click', '.checkbox-box', function(e) {
                e.stopPropagation();
                var $box = $(this);
                var $li = $box.closest('li');

                // 如果父节点不可选，且当前是父节点，则禁止操作
                if ($li.data('unselectable')) {
                    return false;
                }

                if (configs.relationParent) {
                    $box.removeClass('lyear-dropdown-tree-half-checked').toggleClass("lyear-dropdown-tree-checked");

                    if ($box.hasClass('lyear-dropdown-tree-checked')) {
                        $box.siblings('ul').find('.checkbox-box')
                            .not('.lyear-dropdown-tree-checked')
                            .removeClass('lyear-dropdown-tree-half-checked')
                            .addClass('lyear-dropdown-tree-checked');
                    } else {
                        $box.siblings('ul').find('.checkbox-box')
                            .filter('.lyear-dropdown-tree-checked')
                            .removeClass('lyear-dropdown-tree-half-checked')
                            .removeClass('lyear-dropdown-tree-checked');
                    }
                } else {
                    if ($box.hasClass('lyear-dropdown-tree-half-checked')) {
                        $box.removeClass('lyear-dropdown-tree-half-checked').addClass("lyear-dropdown-tree-checked");
                    } else {
                        var $hasChecked = $box.siblings('ul').find('.lyear-dropdown-tree-checked');
                        if ($hasChecked.length > 0) {
                            $box.removeClass('lyear-dropdown-tree-checked').addClass("lyear-dropdown-tree-half-checked");
                        } else {
                            $box.toggleClass("lyear-dropdown-tree-checked");
                        }
                    }
                }

                // 更新父级状态
                $li.parents('li').each(function() {
                    var $all = $(this).find('> ul .checkbox-box');
                    var $parentBox = $(this).find('> .checkbox-box');
                    var $checked = $all.filter('.lyear-dropdown-tree-checked');

                    if ($all.length === $checked.length) {
                        configs.relationChildren && $parentBox.removeClass('lyear-dropdown-tree-half-checked').addClass('lyear-dropdown-tree-checked');
                    } else if ($checked.length === 0) {
                        $parentBox.removeClass('lyear-dropdown-tree-half-checked').removeClass('lyear-dropdown-tree-checked');
                    } else {
                        if (!$parentBox.hasClass('lyear-dropdown-tree-checked')) {
                            $parentBox.addClass('lyear-dropdown-tree-half-checked');
                        }
                    }
                });

                if (configs.checkHandler) configs.checkHandler($li);
                $dropdownTree.find('input[type="text"]').val($this.getSelectedText());
            });

            // 单选逻辑
            $dropdownTree.on('click', '.radio-box', function(e) {
                e.stopPropagation();
                var $box = $(this);
                var $li = $box.closest('li');

                if ($li.data('unselectable')) {
                    return false;
                }

                $dropdownTree.find('.radio-box')
                    .removeClass('lyear-dropdown-tree-half-checked')
                    .removeClass('lyear-dropdown-tree-checked');
                $box.addClass("lyear-dropdown-tree-checked");

                // 单选一般不需要更新父级，但保留原逻辑
                $li.parents('li').each(function() {
                    var $all = $(this).find('> ul .radio-box');
                    var $parentBox = $(this).find('> .radio-box');
                    var $checked = $all.filter('.lyear-dropdown-tree-checked');

                    if ($checked.length === 0) {
                        $parentBox.removeClass('lyear-dropdown-tree-half-checked').removeClass('lyear-dropdown-tree-checked');
                    } else {
                        $parentBox.removeClass('lyear-dropdown-tree-checked').addClass('lyear-dropdown-tree-half-checked');
                    }
                });

                if (configs.checkHandler) configs.checkHandler($li);
                $dropdownTree.find('input[type="text"]').val($this.getSelectedText());
            });
        },

        setSelectedItem: function(idArr) {
            if (!Array.isArray(idArr)) {
                return;
            }
            // 如果是空数组，则清空所有选中
            if (idArr.length === 0) {
                this.refreshTree(); // 👈 清空选中状态 + 清空输入框
                return;
            }

            if (this.configs.multiSelect) {
                idArr.forEach(id => {
                    var $box = this.$element.find('a[data-id="' + id + '"]').prev('i.checkbox-box, i.radio-box');
                    if (!$box.hasClass('lyear-dropdown-tree-checked')) {
                        $box.click();
                    }
                });
            } else {
                var lastId = idArr[idArr.length - 1];
                this.$element.find('a[data-id="' + lastId + '"]').prev('i.radio-box').click();
            }

            this.$element.find('input[type="text"]').val(this.getSelectedText());
        },

        refreshTree: function() {
            this.$element.find(".lyear-dropdown-tree-checked, .lyear-dropdown-tree-half-checked")
                .removeClass("lyear-dropdown-tree-checked lyear-dropdown-tree-half-checked");
            this.$element.find('input[type="text"]').val("");
        },

        getSelectedText: function() {
            var texts = [];
            this.$element.find(".lyear-dropdown-tree-checked").each(function() {
                texts.push($(this).next('a').text().trim());
            });
            return texts.join(this.configs.jsonStr);
        },

        getSelectedID: function() {
            var ids = [];
            this.$element.find(".lyear-dropdown-tree-checked").each(function() {
                ids.push($(this).next('a').data('id'));
            });
            return ids.join(this.configs.jsonStr);
        }
    };

    $.fn.lyearDropdownTree = function(options) {
        var obj = new lyearDropdownTree(this, options);
        return obj.init();
    };

})(jQuery, window, document);
