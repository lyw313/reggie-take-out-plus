// 用户端聊天 API
const chatApi = {
    // 创建会话
    createSession: (type, initialMessage) => {
        return fetch('/chat/session/create', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                type: type || 0,
                source: 'H5',
                initialMessage: initialMessage || ''
            })
        }).then(res => res.json());
    },

    // 获取我的会话列表
    getSessionList: () => {
        return fetch('/chat/session/list').then(res => res.json());
    },

    // 获取会话消息
    getMessages: (sessionId) => {
        return fetch(`/chat/message/${sessionId}`).then(res => res.json());
    },

    // 发送消息
    sendMessage: (sessionId, content, msgType) => {
        return fetch('/chat/message/send', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                sessionId: sessionId,
                content: content,
                msgType: msgType || 0
            })
        }).then(res => res.json());
    },

    // 标记已读
    markRead: (sessionId) => {
        return fetch(`/chat/message/read/${sessionId}`, { method: 'POST' }).then(res => res.json());
    },

    // 获取未读数
    getUnreadCount: (sessionId) => {
        return fetch(`/chat/message/unread/${sessionId}`).then(res => res.json());
    }
};