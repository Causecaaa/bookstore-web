import { createApp } from 'vue';
import ElementPlus from 'element-plus';
import 'element-plus/dist/index.css';
import App from './App.vue';
import { createPinia } from 'pinia';
import router from './router';
import '@/assets/styles/global.css';
import { Toast } from '@nutui/nutui';
import NutUI from '@nutui/nutui';
import '@nutui/nutui/dist/style.css';
import piniaPluginPersistedstate from 'pinia-plugin-persistedstate'


const app = createApp(App);

const pinia = createPinia();
pinia.use(piniaPluginPersistedstate)
app.use(pinia);
app.use(Toast);
app.use(router);
app.use(NutUI);
app.use(ElementPlus);


app.mount('#app');

window.addEventListener('error', (event) => {
    if (event.message && event.message.includes('ResizeObserver loop completed')) {
        event.stopImmediatePropagation();
        console.warn('已屏蔽 ResizeObserver loop 警告');
    }
});

