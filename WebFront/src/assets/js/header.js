import axios from "axios";

export function logout() {
    // 获取当前 token
    const token = localStorage.getItem("token");

    // 发起登出请求，将 token 加入黑名单
    axios.post("http://192.168.31.6:8181/logout", null, {
        headers: {
            Authorization: `Bearer ${token}`,
        },
    })
        .then(() => {
            // 清除本地存储中的 token
            localStorage.removeItem("token");

            // 跳转到登录页面
            window.location.href = "/login";
        })
        .catch((error) => {
            console.error("Logout failed", error);
            window.location.href = "/login";  // 即使失败也跳转到登录页面
        });
}
