// userInfo.js - 个人信息页面脚本

let currentUser = null;

// 页面加载时获取用户信息
document.addEventListener('DOMContentLoaded', function() {
    loadUserInfo();
});

// 加载用户信息
function loadUserInfo() {
    fetch('../api/user', {
        method: 'GET',
        credentials: 'include' // 确保发送session cookie
    })
        .then(response => response.json())
        .then(data => {
            hideElement('loading');

            if (data.success) {
                currentUser = data.data;
                displayUserInfo(data.data);
                showElement('userInfo');
            } else {
                showErrorMessage(data.error || '获取用户信息失败');
            }
        })
        .catch(error => {
            hideElement('loading');
            showErrorMessage('网络错误: ' + error.message);
        });
}

// 显示用户信息
function displayUserInfo(userInfo) {
    document.getElementById('userId').textContent = userInfo.id || 'N/A';
    document.getElementById('username').textContent = userInfo.username || 'N/A';
    document.getElementById('role').textContent = userInfo.role || 'N/A';
    document.getElementById('phone').textContent = userInfo.phone || 'N/A';
    document.getElementById('address').textContent = userInfo.address || 'N/A';
}

// 显示编辑表单
function showEditForm() {
    if (!currentUser) {
        showErrorMessage('用户信息未加载');
        return;
    }

    // 预填充编辑表单
    document.getElementById('editUsername').value = currentUser.username || '';
    document.getElementById('editPhone').value = currentUser.phone || '';
    document.getElementById('editAddress').value = currentUser.address || '';

    hideElement('userInfo');
    showElement('editForm');
}

// 取消编辑
function cancelEdit() {
    showElement('userInfo');
    hideElement('editForm');
    hideElement('successMessage');
}

// 更新用户信息
function updateUserInfo() {
    const newUsername = document.getElementById('editUsername').value.trim();
    const newPhone = document.getElementById('editPhone').value.trim();
    const newAddress = document.getElementById('editAddress').value.trim();

    // 验证输入
    if (!newUsername) {
        showErrorMessage('用户名不能为空');
        return;
    }

    // 准备更新数据
    const updateData = {
        username: newUsername
    };

    if (newPhone) {
        updateData.phone = newPhone;
    }

    if (newAddress) {
        updateData.address = newAddress;
    }

    // 显示加载状态
    const originalButtonText = document.querySelector('#editForm .btn-primary').textContent;
    document.querySelector('#editForm .btn-primary').textContent = '更新中...';
    document.querySelector('#editForm .btn-primary').disabled = true;

    // 发送更新请求
    fetch('../api/user/update', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(updateData),
        credentials: 'include'
    })
        .then(response => response.json())
        .then(data => {
            // 恢复按钮状态
            document.querySelector('#editForm .btn-primary').textContent = originalButtonText;
            document.querySelector('#editForm .btn-primary').disabled = false;

            if (data.success) {
                // 更新成功，重新加载用户信息
                currentUser.username = newUsername;
                if(newPhone) currentUser.phone = newPhone;
                if(newAddress) currentUser.address = newAddress;
                displayUserInfo(currentUser);
                showElement('userInfo');
                hideElement('editForm');

                // 显示成功消息
                document.getElementById('successMessage').textContent = data.message || '信息更新成功';
                showElement('successMessage');

                // 3秒后隐��成功消息
                setTimeout(() => {
                    hideElement('successMessage');
                }, 3000);
            } else {
                showErrorMessage(data.error || '更新失败');
            }
        })
        .catch(error => {
            // 恢复按钮状态
            document.querySelector('#editForm .btn-primary').textContent = originalButtonText;
            document.querySelector('#editForm .btn-primary').disabled = false;

            showErrorMessage('网络错误: ' + error.message);
        });
}

// 显示错误消息
function showErrorMessage(message) {
    Swal.fire({
        title: '错误',
        text: message,
        icon: 'error',
        confirmButtonText: '确定'
    });
}

// 显示元素
function showElement(elementId) {
    document.getElementById(elementId).style.display = 'block';
}

// 隐藏元素
function hideElement(elementId) {
    document.getElementById(elementId).style.display = 'none';
}

// 返回上一页
function goBack() {
    // 检查是否有历史记录，否则跳转到首页
    if (window.history.length > 1) {
        window.history.back();
    } else {
        window.location.href = '../welcome.html';
    }
}
