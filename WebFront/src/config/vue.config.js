module.exports = {
    devServer: {
        proxy: {
            '/book': {
                target: 'http://localhost:8181', // 后端地址
                changeOrigin: true,
                pathRewrite: {
                    '^/book': '/book'  // 重写路径
                }
            }
        }
    }
};
