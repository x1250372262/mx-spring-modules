class SelectTree {
    constructor(container, data, multiple = false, defaultIds = [], inputElement = null) {
        this.container = typeof container === 'string' ? document.getElementById(container) : container;
        this.data = data;
        this.multiple = multiple;
        this.selectedIds = new Set(defaultIds);
        this.nodeMap = new Map();
        // 存储指定的input元素
        this.inputElement = inputElement ?
            (typeof inputElement === 'string' ? document.getElementById(inputElement) : inputElement) :
            null;

        this.flattenData(this.data);
        this.render();
        this.updateDisplay();
        this.bindEvents();
    }

    flattenData(list) {
        list.forEach(item => {
            this.nodeMap.set(item.id, item);
            if (item.children && item.children.length) {
                this.flattenData(item.children);
            }
        });
    }

    render() {
        this.container.classList.add('ts-container');

        const inputHTML = `
          <div class="ts-select-box">
            <div class="ts-text-area"><span class="ts-placeholder">请选择...</span></div>
            <div class="ts-arrow-btn"><div class="ts-arrow-icon"></div></div>
          </div>
        `;

        const treeHTML = `
          <div class="ts-dropdown">
            <div class="ts-tree-wrapper">
              ${this.generateTreeHTML(this.data)}
            </div>
          </div>
        `;

        this.container.innerHTML = inputHTML + treeHTML;

        this.selectBox = this.container.querySelector('.ts-select-box');
        this.textArea = this.container.querySelector('.ts-text-area');
        this.dropdown = this.container.querySelector('.ts-dropdown');
    }

    generateTreeHTML(nodes) {
        let html = '';
        nodes.forEach(node => {
            const hasChildren = node.children && node.children.length > 0;
            const isSelected = this.selectedIds.has(node.id);

            const toggleIcon = hasChildren
                ? `<span class="ts-toggle-icon expanded">▶</span>`
                : `<span class="ts-toggle-icon hidden">▶</span>`;

            let checkHTML = '';
            if (this.multiple) {
                if (!hasChildren) {
                    checkHTML = `<input type="checkbox" class="ts-checkbox" value="${node.id}" ${isSelected ? 'checked' : ''}>`;
                }
            }

            // 单选模式下，父节点不加selected类
            const rowClass = hasChildren ? 'ts-node-content parent-node' : 'ts-node-content';

            // 单选模式下，只有叶子节点且选中时才加selected-bg类
            const selectedClass = !this.multiple && !hasChildren && isSelected ? 'selected-bg' : '';

            html += `
            <div class="ts-node">
              <div class="${rowClass} ${selectedClass}" data-id="${node.id}">
                ${toggleIcon}
                <i class="mdi mdi-cog"></i>
                ${checkHTML}
                <span class="ts-node-text">${node.title}</span>
              </div>
              
              ${hasChildren ? `<div class="ts-children expanded">${this.generateTreeHTML(node.children)}</div>` : ''}
            </div>
          `;
        });
        return html;
    }

    // 获取所有选中节点，按照DOM树顺序排序（下拉框展开时的视觉顺序）
    getSelectedNodesInTreeOrder() {
        if (!this.dropdown) return [];

        const selectedNodes = [];
        const allNodeElements = this.dropdown.querySelectorAll('.ts-node-content');

        // 遍历DOM树中的所有节点元素，按出现顺序收集选中的叶子节点
        allNodeElements.forEach(el => {
            const id = el.dataset.id;
            const nodeData = this.nodeMap.get(id) || this.nodeMap.get(Number(id));

            if (nodeData && this.selectedIds.has(nodeData.id)) {
                const hasChildren = nodeData.children && nodeData.children.length > 0;
                // 只收集叶子节点
                if (!hasChildren) {
                    selectedNodes.push({
                        id: nodeData.id,
                        title: nodeData.title,
                        element: el
                    });
                }
            }
        });

        return selectedNodes;
    }

    // 更新指定的input元素的值
    updateInputValue() {
        if (!this.inputElement) return;

        const selectedNodes = this.getSelectedNodesInTreeOrder();

        if (selectedNodes.length === 0) {
            this.inputElement.value = '';
            return;
        }

        if (this.multiple) {
            // 多选模式：用逗号拼接所有选中的ID，按视觉顺序
            const allIds = selectedNodes.map(node => node.id);
            this.inputElement.value = allIds.join(',');
        } else {
            // 单选模式：只设置第一个选中的ID
            this.inputElement.value = selectedNodes[0].id;
        }
    }

    bindEvents() {
        this.selectBox.addEventListener('click', (e) => {
            e.stopPropagation();
            this.toggleDropdown();
        });

        document.addEventListener('click', (e) => {
            if (!this.container.contains(e.target)) {
                this.dropdown.classList.remove('show');
            }
        });

        this.dropdown.addEventListener('click', (e) => {
            e.stopPropagation();
            const target = e.target;

            if (target.classList.contains('ts-toggle-icon')) {
                this.toggleNode(target);
                return;
            }

            const row = target.closest('.ts-node-content');
            if (!row) return;

            let rawId = row.dataset.id;
            let nodeData = this.nodeMap.get(rawId) || this.nodeMap.get(Number(rawId));

            if (!nodeData) {
                console.error("TreeSelect Error: 找不到 ID 对应的节点数据", rawId);
                return;
            }

            const id = nodeData.id;
            const hasChildren = nodeData.children && nodeData.children.length > 0;

            // 单选模式下禁止选中父节点
            if (!this.multiple && hasChildren) {
                // 如果是父节点，只执行展开/收起操作
                const arrow = row.querySelector('.ts-toggle-icon');
                if (arrow) this.toggleNode(arrow);
                return;
            }

            if (this.multiple) {
                if (hasChildren) {
                    const arrow = row.querySelector('.ts-toggle-icon');
                    if (arrow) this.toggleNode(arrow);
                    return;
                }

                const checkbox = row.querySelector('input[type="checkbox"]');
                if (target !== checkbox && checkbox) {
                    checkbox.checked = !checkbox.checked;
                }

                if (checkbox && checkbox.checked) {
                    this.selectedIds.add(id);
                } else {
                    this.selectedIds.delete(id);
                }
                this.updateDisplay();
                this.updateInputValue();

            } else {
                // 单选逻辑：此时已确保是叶子节点
                this.selectedIds.clear();
                this.selectedIds.add(id);

                // 移除所有选中背景类
                this.dropdown.querySelectorAll('.ts-node-content').forEach(el => {
                    el.classList.remove('selected-bg');
                });

                // 为当前叶子节点添加选中背景类
                row.classList.add('selected-bg');

                this.updateDisplay();
                this.updateInputValue();
                this.dropdown.classList.remove('show');
            }
        });
    }

    // 展开收起
    toggleNode(iconElement) {
        if (iconElement.classList.contains('hidden')) return;
        iconElement.classList.toggle('expanded');
        const nodeRow = iconElement.closest('.ts-node-content');
        const childrenContainer = nodeRow.nextElementSibling;
        if (childrenContainer && childrenContainer.classList.contains('ts-children')) {
            childrenContainer.classList.toggle('expanded');
        }
    }

    // 根据多选/单选不同方式显示
    updateDisplay() {
        const selectedNodes = this.getSelectedNodesInTreeOrder();

        if (selectedNodes.length === 0) {
            this.textArea.innerHTML = `<span class="ts-placeholder">请选择...</span>`;
            this.textArea.title = "";
            return;
        }

        if (this.multiple) {
            // 多选模式：用逗号拼接所有选中的值，按视觉顺序
            const allNames = selectedNodes.map(node => node.title);
            const displayText = allNames.join(', ');
            this.textArea.innerText = displayText;
            this.textArea.title = displayText;
        } else {
            // 单选模式：只显示第一个选中的值
            const displayText = selectedNodes[0].title;
            this.textArea.innerText = displayText;
            this.textArea.title = displayText;
        }
    }

    toggleDropdown() {
        this.dropdown.classList.toggle('show');

        // 当下拉框展开时，自动滚动到第一个选中的项（按照视觉顺序）
        if (this.dropdown.classList.contains('show') && this.selectedIds.size > 0) {
            setTimeout(() => {
                const selectedNodes = this.getSelectedNodesInTreeOrder();
                if (selectedNodes.length > 0) {
                    const firstSelectedElement = selectedNodes[0].element;

                    if (firstSelectedElement) {
                        // 确保元素可见
                        this.expandPathToNode(selectedNodes[0].id);

                        setTimeout(() => {
                            firstSelectedElement.scrollIntoView({ block: 'center', behavior: 'auto' });
                        }, 50);
                    }
                }
            }, 0);
        }
    }

    // 展开到指定节点的路径
    expandPathToNode(nodeId) {
        const node = this.nodeMap.get(nodeId);
        if (!node) return;

        // 递归展开所有父节点
        const expandParents = (currentNode) => {
            this.nodeMap.forEach((item, id) => {
                if (item.children && item.children.some(child => child.id === currentNode.id)) {
                    // 找到父节点，展开它
                    const parentRow = this.dropdown.querySelector(`[data-id="${item.id}"]`);
                    if (parentRow) {
                        const icon = parentRow.querySelector('.ts-toggle-icon');
                        if (icon && icon.classList.contains('expanded') === false && !icon.classList.contains('hidden')) {
                            this.toggleNode(icon);
                        }
                    }
                    expandParents(item);
                }
            });
        };

        expandParents(node);
    }

    getValue() {
        return Array.from(this.selectedIds);
    }

    // 获取按视觉顺序排列的选中值
    getValueInTreeOrder() {
        return this.getSelectedNodesInTreeOrder().map(node => node.id);
    }

    // 设置值
    setValue(ids) {
        this.selectedIds = new Set(ids);

        // 重新渲染
        if (this.dropdown) {
            const treeWrapper = this.dropdown.querySelector('.ts-tree-wrapper');
            if (treeWrapper) {
                treeWrapper.innerHTML = this.generateTreeHTML(this.data);
            }
        }

        this.updateDisplay();
        this.updateInputValue();
    }

    // 清除所有选中
    clearSelection() {
        this.selectedIds.clear();
        this.updateDisplay();
        this.updateInputValue();

        if (this.dropdown) {
            // 更新复选框状态
            if (this.multiple) {
                this.dropdown.querySelectorAll('.ts-checkbox').forEach(cb => {
                    cb.checked = false;
                });
            }

            // 移除选中背景类
            this.dropdown.querySelectorAll('.ts-node-content').forEach(el => {
                el.classList.remove('selected-bg');
            });
        }
    }

    // 展开所有节点
    expandAll() {
        const icons = this.dropdown.querySelectorAll('.ts-toggle-icon:not(.hidden)');
        icons.forEach(icon => {
            if (!icon.classList.contains('expanded')) {
                this.toggleNode(icon);
            }
        });
    }

    // 收起所有节点
    collapseAll() {
        const icons = this.dropdown.querySelectorAll('.ts-toggle-icon:not(.hidden)');
        icons.forEach(icon => {
            if (icon.classList.contains('expanded')) {
                this.toggleNode(icon);
            }
        });
    }
}