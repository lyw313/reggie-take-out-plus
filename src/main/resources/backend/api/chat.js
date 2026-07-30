// 客服端聊天 API
const adminChatApi = {
    // 获取待分配会话
    getPendingSessions: () => fetch('/admin/chat/pending').then(res => res.json()),

    // 接入会话
    acceptSession: (sessionId) => fetch(`/admin/chat/accept/${sessionId}`, { method: 'POST' }).then(res => res.json()),

    // 获取我的会话
    getMySessions: () => fetch('/admin/chat/sessions').then(res => res.json()),

    // 获取消息
    getMessages: (sessionId) => fetch(`/admin/chat/message/${sessionId}`).then(res => res.json()),

    // 发送消息
    sendMessage: (sessionId, content, msgType) => {
        return fetch('/admin/chat/message/send', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ sessionId, content, msgType: msgType || 0 })
        }).then(res => res.json());
    },

    // 关闭会话
    closeSession: (sessionId) => fetch(`/admin/chat/close/${sessionId}`, { method: 'POST' }).then(res => res.json()),

    // 转接会话
    transferSession: (sessionId, toAdminId) => fetch(`/admin/chat/transfer/${sessionId}?toAdminId=${toAdminId}`, { method: 'POST' }).then(res => res.json()),

    // 上线
    goOnline: () => fetch('/admin/chat/online', { method: 'POST' }).then(res => res.json()),

    // 下线
    goOffline: () => fetch('/admin/chat/offline', { method: 'POST' }).then(res => res.json()),

    // 获取在线客服
    getOnlineAdmins: () => fetch('/admin/chat/online-admins').then(res => res.json())
};