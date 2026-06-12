// alert.js - 预警系统页面脚本

// 全局变量
let alertLogs = [];
let alertRules = [];
let editingRuleId = null;
const environmentCache = {};
let autoRefreshTimer = null; // 自动刷新定时器

// 页面加载完成后初始化
document.addEventListener('DOMContentLoaded', async function() {
    // 先加载大棚列表，再加载预警规则和日志
    await loadGreenhouses();
    await loadAlertRules();
    await loadAlertLogs();
    
    // 启动自动刷新（每 5 秒刷新一次预警日志）
    startAutoRefresh();
});

// 刷新预警日志
async function refreshAlertLogs() {
    await loadAlertLogs();
}

// 启动自动刷新
function startAutoRefresh() {
    // 每 5 秒自动刷新一次预警日志
    autoRefreshTimer = setInterval(async () => {
        await refreshAlertLogs();
    }, 5000);
}

// 停止自动刷新
function stopAutoRefresh() {
    if (autoRefreshTimer) {
        clearInterval(autoRefreshTimer);
        autoRefreshTimer = null;
    }
}

// 切换标签页
function switchTab(tabName) {
    // 隐藏所有标签内容
    document.querySelectorAll('.tab-content').forEach(tab => {
        tab.classList.remove('active');
    });

    // 移除所有标签的激活状态
    document.querySelectorAll('.alert-tab').forEach(tab => {
        tab.classList.remove('active');
    });

    // 显示选中的标签内容
    document.getElementById(tabName + '-tab').classList.add('active');

    // 激活选中的标签
    event.target.classList.add('active');
    
    // 切换到预警日志标签页时，如果定时器未运行则启动
    if (tabName === 'logs' && !autoRefreshTimer) {
        startAutoRefresh();
    } else if (tabName !== 'logs') {
        // 切换到其他标签页时停止自动刷新以节省资源
        stopAutoRefresh();
    }
}

// 加载大棚列表
async function loadGreenhouses() {
    try {
        const response = await axios.get('../GreHou/getAllGreenHouseIds');
        if (response.data) {
            const greenhouseIds = response.data;
            const select = document.getElementById('rule-greenhouse');
            
            // 清空选择框
            select.innerHTML = '';
            
            // 添加默认选项
            const defaultOption = document.createElement('option');
            defaultOption.value = '';
            defaultOption.textContent = '请选择大棚';
            select.appendChild(defaultOption);
            
            // 遍历 ID 数组添加选项
            greenhouseIds.forEach(id => {
                const option = document.createElement('option');
                option.value = id;
                option.textContent = `大棚${id}`;
                select.appendChild(option);
            });
        }
    } catch (error) {
        console.error('加载大棚列表失败:', error);
    }
}

// 加载预警规则（适配控制器返回的 List 对象）
async function loadAlertRules() {
    try {
        const response = await axios.get('../alert/getRules');
        if (response.data !== null) {
            alertRules = response.data; // 直接赋值，控制器返回的是List<AlertRule>
            renderAlertRules();
        } else {
            console.error('加载预警规则失败: 返回数据为null');
            Swal.fire({
                title: '错误',
                text: '加载预警规则失败',
                icon: 'error',
                confirmButtonText: '确定'
            });
        }
    } catch (error) {
        console.error('加载预警规则失败:', error);
        Swal.fire({
            title: '错误',
            text: '加载预警规则失败',
            icon: 'error',
            confirmButtonText: '确定'
        });
    }
}

// 渲染预警规则
function renderAlertRules() {
    const tbody = document.getElementById('rules-tbody');
    tbody.innerHTML = '';

    if (alertRules.length === 0) {
        tbody.innerHTML = '<tr><td colspan="8" style="text-align: center;">暂无预警规则</td></tr>';
        return;
    }

    alertRules.forEach(rule => {
        const row = document.createElement('tr');
        row.innerHTML = `
                <td>${rule.id}</td>
                <td>${rule.ruleName}</td>
                <td>${getGreenhouseName(rule.greenhouseId) || '全部大棚'}</td>
                <td>${getMetricText(rule.metric)}</td>
                <td>${rule.min}</td>
                <td>${rule.max}</td>
                <td>${getLevelText(rule.level)}</td>
                <td>${rule.enabled ? '启用' : '禁用'}</td>
                <td>
                    <button class="btn btn-primary" onclick="editRule(${rule.id})">编辑</button>
                    <button class="btn btn-danger" onclick="deleteRule(${rule.id})">删除</button>
                </td>
            `;
        tbody.appendChild(row);
    });
}

// ✅ 新增：批量获取并缓存大棚数据
async function getData(environmentIds) {
    if (!Array.isArray(environmentIds) || environmentIds.length === 0) return;

    // 去重并过滤无效 ID
    const uniqueIds = [...new Set(environmentIds.filter(id => id))];
    const missingIds = uniqueIds.filter(id => !(id in environmentCache));

    if (missingIds.length === 0) return; // 所有数据已缓存

    try {
        // 并发请求缺失的大棚数据
        const requests = missingIds.map(id =>
            axios.get(`../Envi/getEnviById/${id}`).then(res => ({ id, data: res.data }))
        );
        const results = await Promise.all(requests);

        // 写入缓存
        results.forEach(({ id, data }) => {
            environmentCache[id] = data;
        });
    } catch (error) {
        console.error('批量加载大棚数据失败:', error);
    }
}

// ✅ 改造为同步函数：从缓存中获取当前值
function getCurrentValue(environmentId, metric) {
    const env = environmentCache[environmentId];
    if (env && metric in env) {
        return env[metric];
    }
    return 'N/A';
}

// 加载预警日志（适配控制器返回的List对象）
async function loadAlertLogs() {
    try {
        const response = await axios.get('../alert/getLogs');
        if (response.data === null) {
            console.error('加载预警日志失败: 返回数据为null');
            Swal.fire({
                title: '错误',
                text: '加载预警日志失败',
                icon: 'error',
                confirmButtonText: '确定'
            });
            return;
        }
        alertLogs = response.data;

        // 提取所有需要的大棚 ID
        const greenhouseIds = alertLogs.map(log => log.environmentId).filter(id => id);

        // 预加载大棚数据到缓存
        await getData(greenhouseIds);

        // 渲染日志（此时 getCurrentValue 可安全同步调用）
        renderAlertLogs();
    } catch (error) {
        console.error('加载预警日志失败:', error);
        Swal.fire({
            title: '错误',
            text: '加载预警日志失败',
            icon: 'error',
            confirmButtonText: '确定'
        });
    }
}

// 渲染预警日志（适配控制器返回的字段）
function renderAlertLogs() {
    const tbody = document.getElementById('logs-tbody');
    tbody.innerHTML = '';

    if (alertLogs.length === 0) {
        tbody.innerHTML = '<tr><td colspan="9" style="text-align: center;">暂无预警记录</td></tr>';
        return;
    }

    alertLogs.forEach(log => {
        // 获取关联的规则信息
        const rule = alertRules.find(r => r.id === log.ruleId) || {};
        
        // 从缓存中获取环境信息，进而获取大棚 ID
        const env = environmentCache[log.environmentId];
        const greenhouseId = env ? env.greenhouseId : null;

        // 渲染日志行
        const row = document.createElement('tr');
        row.innerHTML = `
                <td>${log.id || 'N/A'}</td>
                <td>${getGreenhouseAddress(greenhouseId) || 'N/A'}</td>
                <td>${getMetricText(rule.metric) || 'N/A'}</td>
                <td>${rule.min || 'N/A'} - ${rule.max || 'N/A'}</td>
                <td>${getCurrentValue(log.environmentId,rule.metric) || 'N/A'}</td>
                <td>
                    <span class="alert-status" style="background-color: ${getLevelColor(log.alertLevel)};">
                        ${getLevelText(log.alertLevel)}
                    </span>
                </td>
                <td>${formatDateTime(log.alertTime) || 'N/A'}</td>
                <td>
                    <span class="alert-status ${log.isResolved ? 'status-resolved' : 'status-unresolved'}">
                        ${log.isResolved ? '已解决' : '未解决'}
                    </span>
                </td>
                <td>
                    ${log.isResolved ?
            '<button class="btn btn-secondary" onclick="markAsUnresolved(' + log.id + ')" disabled>已解决</button>' :
            '<button class="btn btn-success" onclick="markAsResolved(' + log.id + ')">标记为已解决</button>'
        }
                </td>
            `;
        tbody.appendChild(row);
    });
}

// 获取大棚名称
function getGreenhouseName(greenhouseId) {
    if (!greenhouseId) return '';
    // 这里可以从缓存的大棚列表中查找，简化处理直接返回 ID
    return `大棚${greenhouseId}`;
}

// 获取大棚地址
function getGreenhouseAddress(environmentId) {
    return `大棚${environmentId || '未知'}`;
}

// 获取预警级别颜色
function getLevelColor(level) {
    switch(level) {
        case 'YELLOW': return '#baaa2b';
        case 'ORANGE': return '#ff9800';
        case 'RED': return '#f44336';
        default: return '#9e9e9e';
    }
}

// 获取预警级别文本
function getLevelText(level) {
    switch(level) {
        case 'YELLOW': return '黄色预警';
        case 'ORANGE': return '橙色预警';
        case 'RED': return '红色预警';
        default: return level;
    }
}

// 获取指标文本
function getMetricText(metric) {
    switch(metric) {
        case 'temp': return '温度';
        case 'hum': return '湿度';
        case 'co2': return '二氧化碳';
        case 'light': return '光照';
        default: return metric;
    }
}

// 格式化日期时间
function formatDateTime(dateString) {
    if (!dateString) return 'N/A';
    const date = new Date(dateString);
    return date.toLocaleString('zh-CN');
}

// 标记为已解决
async function markAsResolved(logId) {
    try {
        const response = await axios.post('../alert/updateLogStatus/' + logId + '/1');
        if (response.data.success) {
            Swal.fire({
                title: '成功',
                text: '预警状态已更新',
                icon: 'success',
                confirmButtonText: '确定'
            });
            // 重新加载日志
            await loadAlertLogs();
        } else {
            Swal.fire({
                title: '错误',
                text: '更新预警状态失败: ' + response.data.message,
                icon: 'error',
                confirmButtonText: '确定'
            });
        }
    } catch (error) {
        console.error('更新预警状态失败:', error);
        Swal.fire({
            title: '错误',
            text: '更新预警状态失败',
            icon: 'error',
            confirmButtonText: '确定'
        });
    }
}

// 标记为未解决
async function markAsUnresolved(logId) {
    try {
        const response = await axios.post('../alert/updateLogStatus/' + logId + '/0');
        if (response.data.success) {
            Swal.fire({
                title: '成功',
                text: '预警状态已更新',
                icon: 'success',
                confirmButtonText: '确定'
            });
            // 重新加载日志
            await loadAlertLogs();
        } else {
            Swal.fire({
                title: '错误',
                text: '更新预警状态失败: ' + response.data.message,
                icon: 'error',
                confirmButtonText: '确定'
            });
        }
    } catch (error) {
        console.error('更新预警状态失败:', error);
        Swal.fire({
            title: '错误',
            text: '更新预警状态失败',
            icon: 'error',
            confirmButtonText: '确定'
        });
    }
}

// 编辑规则
function editRule(ruleId) {
    const rule = alertRules.find(r => r.id === ruleId);
    if (rule) {
        document.getElementById('rule-name').value = rule.ruleName;
        document.getElementById('rule-greenhouse').value = rule.greenhouseId || '';
        document.getElementById('rule-metric').value = rule.metric;
        document.getElementById('rule-min').value = rule.min;
        document.getElementById('rule-max').value = rule.max;
        document.getElementById('rule-level').value = rule.level;
        document.getElementById('rule-enabled').value = rule.enabled;

        editingRuleId = ruleId;
    }
}

// 保存规则
async function saveRule() {
    const ruleData = {
        ruleName: document.getElementById('rule-name').value,
        greenhouseId: document.getElementById('rule-greenhouse').value ? parseInt(document.getElementById('rule-greenhouse').value) : null,
        metric: document.getElementById('rule-metric').value,
        min: parseFloat(document.getElementById('rule-min').value),
        max: parseFloat(document.getElementById('rule-max').value),
        level: document.getElementById('rule-level').value,
        enabled: parseInt(document.getElementById('rule-enabled').value)
    };

    if (!ruleData.ruleName || !ruleData.metric || isNaN(ruleData.min) || isNaN(ruleData.max) || !ruleData.level) {
        Swal.fire({
            title: '提示',
            text: '请填写完整信息，包括最小值和最大值',
            icon: 'warning',
            confirmButtonText: '确定'
        });
        return;
    }

    try {
        let response;
        if (editingRuleId) {
            // 更新现有规则
            ruleData.id = editingRuleId;
            response = await axios.post('../alert/updateRule', ruleData);
        } else {
            // 添加新规则
            response = await axios.post('../alert/addRule', ruleData);
        }

        if (response.data.success) {
            Swal.fire({
                title: '成功',
                text: editingRuleId ? '规则更新成功' : '规则添加成功',
                icon: 'success',
                confirmButtonText: '确定'
            });

            // 重置表单
            resetRuleForm();

            // 重新加载规则
            await loadAlertRules();
        } else {
            Swal.fire({
                title: '错误',
                text: `操作失败: ${response.data.message}`,
                icon: 'error',
                confirmButtonText: '确定'
            });
        }
    } catch (error) {
        console.error('保存规则失败:', error);
        Swal.fire({
            title: '错误',
            text: '保存规则失败',
            icon: 'error',
            confirmButtonText: '确定'
        });
    }
}

// 删除规则
async function deleteRule(ruleId) {
    if (confirm('确定要删除这个预警规则吗？')) {
        try {
            const response = await axios.post('../alert/deleteRule/' + ruleId);
            if (response.data.success) {
                Swal.fire({
                    title: '成功',
                    text: '规则删除成功',
                    icon: 'success',
                    confirmButtonText: '确定'
                });

                // 重新加载规则
                await loadAlertRules();
            } else {
                Swal.fire({
                    title: '错误',
                    text: `删除失败: ${response.data.message}`,
                    icon: 'error',
                    confirmButtonText: '确定'
                });
            }
        } catch (error) {
            console.error('删除规则失败:', error);
            Swal.fire({
                title: '错误',
                text: '删除规则失败',
                icon: 'error',
                confirmButtonText: '确定'
            });
        }
    }
}

// 重置规则表单
function resetRuleForm() {
    document.getElementById('rule-name').value = '';
    document.getElementById('rule-greenhouse').value = '';
    document.getElementById('rule-metric').value = '';
    document.getElementById('rule-min').value = '';
    document.getElementById('rule-max').value = '';
    document.getElementById('rule-level').value = '';
    document.getElementById('rule-enabled').value = '1';
    editingRuleId = null;
}

// 页面加载完成后初始化WebSocket
window.addEventListener('load', () => {
    window.webSocketManager.initWebSocket();
});
