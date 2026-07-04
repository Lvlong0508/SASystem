class WebSocketManager {
    constructor() {
        this.alertQueue = [];
        this.isShowingAlert = false;
        this.socket = null;
    }

    initWebSocket() {
        const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
        const host = window.location.host;
        const pathParts = window.location.pathname.split('/');
        const contextPath = pathParts.length > 1 ? '/' + pathParts[1] : '';
        const wsUrl = `${protocol}//${host}${contextPath}/websocket`;

        this.socket = new WebSocket(wsUrl);

        this.socket.onopen = (event) => {
            console.log('WebSocket连接已建立');
        };

        this.socket.onmessage = (event) => {
            console.log('收到预警消息:', event.data);
            this.alertQueue.push(event.data);
            this.showNextAlert();
        };

        this.socket.onclose = (event) => {
            console.log('WebSocket连接已关闭');
            setTimeout(() => this.initWebSocket(), 5000);
        };

        this.socket.onerror = (error) => {
            console.error('WebSocket错误:', error);
        };
    }

    showNextAlert() {
        if (this.isShowingAlert || this.alertQueue.length === 0) return;

        this.isShowingAlert = true;
        const message = this.alertQueue.shift();

        Swal.fire({
            title: '实时预警',
            text: message,
            icon: 'warning',
            confirmButtonText: '知道了',
            timer: 10000,
            timerProgressBar: true
        }).then(() => {
            this.isShowingAlert = false;
            this.showNextAlert();
        });
    }
}

// 全局实例
window.webSocketManager = new WebSocketManager();
