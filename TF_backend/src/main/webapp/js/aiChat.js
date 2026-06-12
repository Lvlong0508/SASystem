document.addEventListener('DOMContentLoaded', function() {
    const chatMessages = document.getElementById('chat-messages');
    const userInput = document.getElementById('user-input');
    const sendBtn = document.getElementById('send-btn');

    // 添加回车键发送功能
    userInput.addEventListener('keypress', function(e) {
        if (e.key === 'Enter') {
            sendQuestion();
        }
    });

    sendBtn.addEventListener('click', sendQuestion);

    function sendQuestion() {
        const message = userInput.value.trim();
        if (!message) return;

        // 显示用户消息
        addMessage(message, 'user');
        userInput.value = '';

        // 显示输入框的加载状态
        const typingIndicator = document.createElement('div');
        typingIndicator.className = 'typing-indicator';
        typingIndicator.innerHTML = '<span></span><span></span><span></span>';
        chatMessages.appendChild(typingIndicator);
        chatMessages.scrollTop = chatMessages.scrollHeight;

        // 发送请求到后端
        fetch('../chat/ask', {
            method: 'POST',
            headers: {
                'Content-Type': 'text/plain'
            },
            body: message
        })
            .then(response => {
                if (!response.ok) {
                    throw new Error('网络错误');
                }
                return response.json();
            })
            .then(data => {
                // 移除输入框的加载状态
                chatMessages.removeChild(typingIndicator);

                // 显示AI回复
                if (data.content) {
                    addMessage(data.content, 'assistant');
                } else if (data.error) {
                    addMessage(`错误: ${data.error}`, 'assistant');
                }
            })
            .catch(error => {
                // 移除输入框的加载状态
                chatMessages.removeChild(typingIndicator);
                addMessage(`请求失败: ${error.message}`, 'assistant');
            });
    }

    function addMessage(text, sender) {
        const messageDiv = document.createElement('div');
        messageDiv.className = `message ${sender}`;
        messageDiv.textContent = text;
        chatMessages.appendChild(messageDiv);
        chatMessages.scrollTop = chatMessages.scrollHeight;
    }

    // 初始化时发送欢迎消息
    setTimeout(() => {
        addMessage('欢迎使用通义千问智能助手！你可以问我任何问题，我会尽力提供帮助。', 'assistant');
    }, 1000);
});