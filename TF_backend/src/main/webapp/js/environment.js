// script.js
class EnvironmentManager {
    constructor() {
        this.currentPage = 1;
        this.pageSize = 7;
        this.totalRecords = 0;
        this.totalPages = 0;
        this.searchTerm = '';
        this.allData = []; // 存储所有数据用于分页和搜索

        this.init();
    }

    init() {
        this.bindEvents();
        this.loadData();
        this.initWebSocket();
    }

    bindEvents() {
        // 搜索按钮
        const searchBtn = document.getElementById('searchBtn');
        if (searchBtn) {
            searchBtn.addEventListener('click', async () => {
                const ghId = document.getElementById('searchInput').value.trim();
                if (!ghId) {
                    Swal.fire({
                        title: '提示',
                        text: '请输入大棚ID',
                        icon: 'warning',
                        confirmButtonText: '确定'
                    });
                    return;
                }
                document.getElementById('searchInput').value = '';
                this.currentPage = 1;
                await this.searchByGreenhouseId(ghId);
            });
        }

        // 刷新按钮
        const refreshBtn = document.getElementById('refreshBtn');
        if (refreshBtn) {
            refreshBtn.addEventListener('click', () => {
                this.loadData();
            });
        }

        // 添加按钮
        const addBtn = document.getElementById('addBtn');
        if (addBtn) {
            addBtn.addEventListener('click', () => {
                this.openModal('add');
            });
        }

        // 分页按钮
        const prevPageBtn = document.getElementById('prevPage');
        const nextPageBtn = document.getElementById('nextPage');
        if (prevPageBtn) {
            prevPageBtn.addEventListener('click', () => {
                if (this.currentPage > 1) {
                    this.currentPage--;
                    this.renderTableWithPagination();
                }
            });
        }
        if (nextPageBtn) {
            nextPageBtn.addEventListener('click', () => {
                if (this.currentPage < this.totalPages) {
                    this.currentPage++;
                    this.renderTableWithPagination();
                }
            });
        }

        // 模态框相关
        const modal = document.getElementById('modal');
        const closeBtn = document.querySelector('.close');
        const cancelBtn = document.getElementById('cancelBtn');

        if (closeBtn) {
            closeBtn.addEventListener('click', () => {
                modal.style.display = 'none';
            });
        }

        if (cancelBtn) {
            cancelBtn.addEventListener('click', () => {
                modal.style.display = 'none';
            });
        }

        if (modal) {
            window.addEventListener('click', (event) => {
                if (event.target === modal) {
                    modal.style.display = 'none';
                }
            });
        }

        // 表单提交
        const enviForm = document.getElementById('enviForm');
        if (enviForm) {
            enviForm.addEventListener('submit', (e) => {
                e.preventDefault();
                this.saveEnvironment();
            });
        }

        // 搜索输入框回车事件
        const searchInput = document.getElementById('searchInput');
        if (searchInput) {
            searchInput.addEventListener('keypress', async (e) => {
                if (e.key === 'Enter') {
                    e.preventDefault();
                    const ghId = searchInput.value.trim();
                    if (!ghId) {
                        Swal.fire({
                            title: '提示',
                            text: '请输入大棚ID',
                            icon: 'warning',
                            confirmButtonText: '确定'
                        });
                        return;
                    }
                    searchInput.value = '';
                    this.currentPage = 1;
                    await this.searchByGreenhouseId(ghId);
                }
            });
        }
    }

    async loadData() {
        try {
            const tableBody = document.getElementById('tableBody');
            if (tableBody) {
                tableBody.innerHTML = '<tr><td colspan="8" style="text-align: center; padding: 20px;">加载中...</td></tr>';
            }

            const response = await fetch('../Envi/getAllEnvi');

            console.log('响应状态:', response.status);
            console.log('响应头:', [...response.headers.entries()]);

            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}, statusText: ${response.statusText}`);
            }

            const data = await response.json();

            if (!Array.isArray(data)) {
                throw new Error('后端返回的数据格式不正确，期望数组格式');
            }

            this.allData = data;

            this.totalRecords = data.length;
            this.totalPages = Math.ceil(this.totalRecords / this.pageSize);

            this.renderTableWithPagination();

        } catch (error) {
            console.error('加载数据失败:', error);
            const tableBody = document.getElementById('tableBody');
            if (tableBody) {
                tableBody.innerHTML = `<tr><td colspan="8" style="text-align: center; padding: 20px; color: #ff4757;">加载失败: ${error.message}<br>请检查后端服务是否正常运行</td></tr>`;
            }
            Swal.fire({
                title: '错误',
                text: `加载数据失败: ${error.message}\n\n请错误确保后端服务正在运行，并且API端点 ../Envi/getAllEnvi 可访问`,
                icon: 'error',
                confirmButtonText: '确定'
            });
        }
    }

    renderTableWithPagination() {
        this.totalRecords = this.allData.length;
        this.totalPages = Math.ceil(this.totalRecords / this.pageSize);

        const startIndex = (this.currentPage - 1) * this.pageSize;
        const endIndex = Math.min(startIndex + this.pageSize, this.allData.length);
        const pageData = this.allData.slice(startIndex, endIndex);

        this.renderTable(pageData);
        this.updatePagination();
    }

    async searchByGreenhouseId(ghId) {
        try {
            const tableBody = document.getElementById('tableBody');
            if (tableBody) {
                tableBody.innerHTML = '<tr><td colspan="8" style="text-align: center; padding: 20px;">加载中...</td></tr>';
            }

            const response = await fetch(`../Envi/getAllEnviByGreHouId/${ghId}`);

            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}, statusText: ${response.statusText}`);
            }

            const data = await response.json();

            if (!Array.isArray(data)) {
                throw new Error('后端返回的数据格式不正确，期望数组格式');
            }

            this.allData = data;

            this.totalRecords = this.allData.length;
            this.totalPages = Math.ceil(this.totalRecords / this.pageSize);

            this.renderTableWithPagination();

        } catch (error) {
            console.error('搜索失败:', error);
            const tableBody = document.getElementById('tableBody');
            if (tableBody) {
                tableBody.innerHTML = `<tr><td colspan="8" style="text-align: center; padding: 20px; color: #ff4757;">搜索失败: ${error.message}</td></tr>`;
            }
            Swal.fire({
                title: '错误',
                text: `搜索失败: ${error.message}\n\n请确保大棚ID有效且后端服务正常运行`,
                icon: 'error',
                confirmButtonText: '确定'
            });
        }
    }

    renderTable(data) {
        const tableBody = document.getElementById('tableBody');
        if (!tableBody) return;

        tableBody.innerHTML = '';

        if (data.length === 0) {
            const row = document.createElement('tr');
            row.innerHTML = `<td colspan="8" style="text-align: center; padding: 20px;">暂无数据</td>`;
            tableBody.appendChild(row);
            return;
        }

        data.forEach(item => {
            let formattedTime = 'N/A';
            if (item.createdAt) {
                formattedTime = new Date(item.createdAt).toLocaleString('zh-CN', {
                    year: 'numeric',
                    month: '2-digit',
                    day: '2-digit',
                    hour: '2-digit',
                    minute: '2-digit'
                });
            }

            const row = document.createElement('tr');
            row.innerHTML = `
                <td>${item.id || 'N/A'}</td>
                <td>${item.greenhouseId !== undefined ? item.greenhouseId : 'N/A'}</td>
                <td>${item.temp !== undefined ? parseFloat(item.temp).toFixed(2) + '°C' : 'N/A'}</td>
                <td>${item.hum !== undefined ? parseFloat(item.hum).toFixed(2) + '%' : 'N/A'}</td>
                <td>${item.co2 !== undefined ? parseFloat(item.co2).toFixed(2) + ' ppm' : 'N/A'}</td>
                <td>${item.light !== undefined ? parseInt(item.light) + ' lux' : 'N/A'}</td>
                <td>${formattedTime}</td>
                <td>
                    <button class="operation-btn delete-btn" onclick="envManager.deleteEnvironment(${item.id || 0})">删除</button>
                </td>
            `;
            tableBody.appendChild(row);
        });
    }

    updatePagination() {
        const totalRecordsEl = document.getElementById('totalRecords');
        const currentPageEl = document.getElementById('currentPage');
        const totalPagesEl = document.getElementById('totalPages');

        if (totalRecordsEl) totalRecordsEl.textContent = this.totalRecords;
        if (currentPageEl) currentPageEl.textContent = this.currentPage;
        if (totalPagesEl) totalPagesEl.textContent = this.totalPages;

        const prevPageBtn = document.getElementById('prevPage');
        const nextPageBtn = document.getElementById('nextPage');

        if (prevPageBtn) prevPageBtn.disabled = this.currentPage === 1;
        if (nextPageBtn) nextPageBtn.disabled = this.currentPage === this.totalPages || this.totalPages === 0;

        const pageNumbers = document.getElementById('pageNumbers');
        if (!pageNumbers) return;

        pageNumbers.innerHTML = '';

        if (this.totalPages === 0) return;

        const startPage = Math.max(1, this.currentPage - 2);
        const endPage = Math.min(this.totalPages, this.currentPage + 2);

        for (let i = startPage; i <= endPage; i++) {
            const pageBtn = document.createElement('button');
            pageBtn.textContent = i;
            pageBtn.className = i === this.currentPage ? 'active' : '';
            pageBtn.addEventListener('click', () => {
                this.currentPage = i;
                this.renderTableWithPagination();
            });
            pageNumbers.appendChild(pageBtn);
        }
    }

    openModal(mode) {
        const modal = document.getElementById('modal');
        const form = document.getElementById('enviForm');
        const title = document.getElementById('modalTitle');

        if (mode === 'add') {
            if (title) title.textContent = '添加环境数据';
            if (form) form.reset();
        }

        if (modal) modal.style.display = 'block';
    }

    async saveEnvironment() {
        const formData = new FormData(document.getElementById('enviForm'));
        const environmentData = {
            greenhouseId: parseInt(formData.get('greenhouse_id') || null),
            temp: parseFloat(formData.get('temp') || null),
            hum: parseFloat(formData.get('hum') || null),
            co2: parseFloat(formData.get('co2') || null),
            light: parseInt(formData.get('light') || null)
        };

        try {
            const response = await fetch('../Envi/addEnvi', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(environmentData)
            });

            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }

            const modal = document.getElementById('modal');
            if (modal) modal.style.display = 'none';
            this.loadData();

            Swal.fire({
                title: '成功',
                text: '环境数据添加成功！',
                icon: 'success',
                confirmButtonText: '确定'
            });
        } catch (error) {
            console.error('保存环境数据失败:', error);
            Swal.fire({
                title: '错误',
                text: '保存环境数据失败，请重试',
                icon: 'error',
                confirmButtonText: '确定'
            });
        }
    }

    async deleteEnvironment(id) {
        if (!confirm('确定要删除这条环境数据吗？删除后无法恢复！')) {
            return;
        }

        try {
            const response = await fetch(`../Envi/deleteEnvi/${id}`, {
                method: 'GET'
            });

            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }

            this.loadData();
            Swal.fire({
                title: '成功',
                text: '环境数据删除成功！',
                icon: 'success',
                confirmButtonText: '确定'
            });
        } catch (error) {
            console.error('删除环境数据失败:', error);
            Swal.fire({
                title: '错误',
                text: '删除环境数据失败，请重试',
                icon: 'error',
                confirmButtonText: '确定'
            });
        }
    }

    initWebSocket() {
        window.webSocketManager.initWebSocket();
    }
}

// 初始化应用
let envManager;
document.addEventListener('DOMContentLoaded', () => {
    envManager = new EnvironmentManager();
});