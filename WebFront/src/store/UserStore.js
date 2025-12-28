import { defineStore } from "pinia";

export const useUserStore = defineStore("user", {
    state: () => ({
        token: null,
        username: null,
        userId: null,
        role: null,
        status: null,
    }),
    actions: {
        setToken(token) {
            this.token = token;
        },
        setUsername(username) {
            this.username = username;
        },
        setUserId(id) {
            this.userId = id;
        },
        setRole(role) {
            this.role = role;
        },
        setStatus(status) {
            this.status = status;
        },
        clearUser() {
            this.token = null;
            this.username = null;
            this.userId = null;
            this.role = null;
            this.status = null;
        },
    },
    persist: true,
});
