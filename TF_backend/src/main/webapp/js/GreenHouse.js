// 确保axios可用
if (typeof axios === 'undefined') {
    // 如果axios未定义，尝试从window对象获取
    if (typeof window !== 'undefined' && window.axios) {
        axios = window.axios;
    } else {
        // 如果仍然无法获取axios，抛出错误提示
        throw new Error('axios is not defined. Please make sure axios.js is properly included before this script.');
    }
}

// GreenHouse Vue Component
const GreenHouseApp = {
    data() {
        return {
            greenhouseToDelete: null,
            showDeleteConfirm: false,
            greenhouses: [],
            loading: true,
            error: '',
            successMessage: '',
            currentTime: '',
            showAddModal: false,
            adding: false,
            newGreenhouse: {
                name: '',
                address: '',
                area: '',
                status: ''
            },
            newEnvironment: {
                temp: '',
                hum: '',
                co2: '',
                light: ''
            },
            deleting: false,
            // 添加用于显示详细信息的属性
            showDetailModal: false,
            detailLoading: false,
            greenhouseDetail: null,
            environmentDetail: null,
            // 添加编辑模式相关属性
            isEditMode: false,
            editGreenhouse: {
                name: '',
                address: '',
                area: '',
                status: ''
            },
            editEnvironment: {
                temp: '',
                hum: '',
                co2: '',
                light: ''
            }
        };
    },
    computed: {
        totalGreenhouses() {
            return this.greenhouses.length;
        },
        activeGreenhouses() {
            return this.greenhouses.filter(g => g.status === 'OPEN').length;
        },
        inactiveGreenhouses() {
            return this.greenhouses.filter(g => g.status !== 'OPEN').length;
        }
    },
    mounted() {
        this.updateCurrentTime();
        // 页面加载时自动获取数据
        this.getGreenHouseData();

        // 更新时间显示
        setInterval(() => {
            this.updateCurrentTime();
        }, 1000);
    },
    methods: {
        async getGreenHouseData() {
            this.loading = true;
            this.error = '';
            this.successMessage = '';

            try {
                const response = await axios.get('../GreHou/getAllGreenHouse');
                this.greenhouses = response.data;
            } catch (error) {
                Swal.fire({
                    title: '错误',
                    text: '获取数据失败: ' + (error.message || '网络连接错误'),
                    icon: 'error',
                    confirmButtonText: '确定'
                });
            } finally {
                this.loading = false;
            }
        },

        updateCurrentTime() {
            const now = new Date();
            this.currentTime = now.toLocaleString('zh-CN', {
                year: 'numeric',
                month: '2-digit',
                day: '2-digit',
                hour: '2-digit',
                minute: '2-digit',
                second: '2-digit'
            });
        },

        // 刷新数据方法
        refreshData() {
            this.deleting = false;
            this.getGreenHouseData();
        },

        // 打开新增大棚弹窗
        openAddModal() {
            this.showAddModal = true;
        },

        // 关闭新增大棚弹窗
        closeAddModal() {
            this.showAddModal = false;
            this.resetForm();
        },

        // 重置表单
        resetForm() {
            this.newGreenhouse = {
                name: '',
                address: '',
                area: '',
                status: ''
            };
            this.newEnvironment = {
                temp: '',
                hum: '',
                co2: '',
                light: ''
            };
            this.successMessage = '';
            this.error = '';
        },

        // 添加大棚
        async addGreenHouse() {
            this.adding = true;
            this.error = '';
            this.successMessage = '';

            try {
                // 验证必填字段
                if (!this.newGreenhouse.name || !this.newGreenhouse.address ||
                    !this.newGreenhouse.area || !this.newGreenhouse.status) {
                    throw new Error('请填写所有必填字段');
                }

                const requestData = {
                    name: this.newGreenhouse.name,
                    address: this.newGreenhouse.address,
                    area: parseFloat(this.newGreenhouse.area),
                    status: this.newGreenhouse.status,
                    temp: parseFloat(this.newEnvironment.temp) || 0,
                    hum: parseFloat(this.newEnvironment.hum) || 0,
                    co2: parseFloat(this.newEnvironment.co2) || 0,
                    light: parseFloat(this.newEnvironment.light) || 0
                };

                const response = await axios.post('../GreHou/addGreenHouse', requestData, {
                    headers: {
                        'Content-Type': 'application/json;charset=UTF-8'
                    }
                });

                if (response.data.success) {
                    this.successMessage = response.data.message || '大棚添加成功！';
                    this.resetForm();
                    this.showAddModal = false;

                    setTimeout(() => {
                        this.getGreenHouseData();
                    }, 1000);
                } else {
                    throw new Error(response.data.message || '添加失败');
                }
            } catch (error) {
                Swal.fire({
                    title: '错误',
                    text: '添加失败: ' + (error.message || '服务器错误'),
                    icon: 'error',
                    confirmButtonText: '确定'
                });
            } finally {
                this.adding = false;
            }
        },

        // 打开删除确认对话框
        openDeleteConfirm(greenhouse) {
            event.stopPropagation(); // 阻止事件冒泡
            this.greenhouseToDelete = greenhouse;
            this.showDeleteConfirm = true;
        },

        // 确认删除
        async confirmDelete() {
            if (!this.greenhouseToDelete || !this.greenhouseToDelete.id) return;

            this.deleting = true;
            try {
                const response = await axios.delete(`../GreHou/deleteGreenHouse/${this.greenhouseToDelete.id}`);

                if (response.data.success) {
                    this.successMessage = response.data.message || '大棚删除成功！';

                    // 从列表中移除已删除的大棚
                    this.greenhouses = this.greenhouses.filter(g => g.id !== this.greenhouseToDelete.id);

                    // 延迟关闭成功消息
                    setTimeout(() => {
                        this.successMessage = '';
                    }, 3000);
                } else {
                    throw new Error(response.data.message || '删除失败');
                }
            } catch (error) {
                Swal.fire({
                    title: '错误',
                    text: '删除失败: ' + (error.message || '服务器错误'),
                    icon: 'error',
                    confirmButtonText: '确定'
                });
            } finally {
                this.deleting = false;
                this.cancelDelete();
            }
        },

        // 取消删除
        cancelDelete() {
            this.showDeleteConfirm = false;
            this.greenhouseToDelete = null;
        },

        // 显示大棚详细信息
        async showGreenhouseDetail(greenhouseId) {
            this.showDetailModal = true;
            this.detailLoading = true;
            this.greenhouseDetail = null;
            this.environmentDetail = null;
            this.error = '';

            try {
                const response = await axios.get(`../GreHou/getGreHouWithEnvi/${greenhouseId}`);
                if (response.data) {
                    this.greenhouseDetail = response.data.greenHouse;
                    this.environmentDetail = response.data.environment;
                } else {
                    throw new Error('未获取到详细信息');
                }
            } catch (error) {
                Swal.fire({
                    title: '错误',
                    text: '获取详细信息失败: ' + (error.message || '网络连接错误'),
                    icon: 'error',
                    confirmButtonText: '确定'
                });
            } finally {
                this.detailLoading = false;
            }
        },

        // 关闭详细信息弹窗
        closeDetailModal() {
            this.showDetailModal = false;
            this.greenhouseDetail = null;
            this.environmentDetail = null;
            // 关闭弹窗时退出编辑模式
            this.isEditMode = false;
        },

        // 进入编辑模式
        enterEditMode() {
            this.isEditMode = true;
            // 初始化编辑数据为当前数据
            this.editGreenhouse = {
                name: this.greenhouseDetail.name || '',
                address: this.greenhouseDetail.address || '',
                area: this.greenhouseDetail.area || '',
                status: this.greenhouseDetail.status || 'CLOSED'
            };
            this.editEnvironment = {
                temp: this.environmentDetail.temp !== null ? this.environmentDetail.temp : '',
                hum: this.environmentDetail.hum !== null ? this.environmentDetail.hum : '',
                co2: this.environmentDetail.co2 !== null ? this.environmentDetail.co2 : '',
                light: this.environmentDetail.light !== null ? this.environmentDetail.light : ''
            };
        },

        // 取消编辑
        cancelEdit() {
            this.isEditMode = false;
        },

        // 保存编辑
        async saveEdit() {
            try {
                // 构造请求数据
                const requestData = {
                    name: this.editGreenhouse.name,
                    address: this.editGreenhouse.address,
                    area: parseFloat(this.editGreenhouse.area) || 0,
                    status: this.editGreenhouse.status,
                    temp: parseFloat(this.editEnvironment.temp) || 0,
                    hum: parseFloat(this.editEnvironment.hum) || 0,
                    co2: parseFloat(this.editEnvironment.co2) || 0,
                    light: parseFloat(this.editEnvironment.light) || 0
                };

                // 发送更新请求
                const response = await axios.post(`../GreHou/updateGreenHouse/${this.greenhouseDetail.id}`, requestData, {
                    headers: {
                        'Content-Type': 'application/json;charset=UTF-8'
                    }
                });

                if (response.data.success) {
                    // 更新成功，刷新数据
                    this.successMessage = response.data.message || '大棚信息更新成功！';
                    this.isEditMode = false;

                    // 重新加载详细信息
                    await this.showGreenhouseDetail(this.greenhouseDetail.id);

                    // 重新加载列表数据
                    await this.getGreenHouseData();

                    // 3秒后清除成功消息
                    setTimeout(() => {
                        this.successMessage = '';
                    }, 3000);
                } else {
                    throw new Error(response.data.message || '更新失败');
                }
            } catch (error) {
                Swal.fire({
                    title: '错误',
                    text: '更新失败: ' + (error.message || '服务器错误'),
                    icon: 'error',
                    confirmButtonText: '确定'
                });
            }
        }
    }
};

// 导出组件
if (typeof module !== 'undefined' && module.exports) {
    module.exports = GreenHouseApp;
} else if (typeof window !== 'undefined') {
    // 在浏览器环境中将组件注册到全局对象
    window.GreenHouseApp = GreenHouseApp;
}