import md5 from 'md5';

interface RequestConfig {
  url: string;
  method: string;
  data?: any;
  params?: any;
}

//根据请求的地址，方式，参数，统一计算出当前请求的 md5 值作�?key
const getRequestKey = (config: RequestConfig) => {
    if (!config) {
        // 如果没有获取到请求的相关配置信息，根据时间戳生成
        return md5(String(Date.now()));
    }

    const data = typeof config.data === 'string' ? config.data : JSON.stringify(config.data);
    return md5(config.url + '&' + config.method + '&' + data);
}

// 存储 key �?
const pending: Record<string, boolean> = {};
// 检�?key �?
const checkPending = (key: string) => !!pending[key];
// 删除 key �?
const removePending = (key: string) => {
    delete pending[key];
};

export {
    getRequestKey,
    pending,
    checkPending,
    removePending
}

