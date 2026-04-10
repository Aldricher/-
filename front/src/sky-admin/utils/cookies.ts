import Cookies from 'js-cookie';

const serializeCookieValue = (value: Record<string, any> | string) =>
  typeof value === 'string' ? value : JSON.stringify(value);

// App
const sidebarStatusKey = 'sidebar_status';
export const getSidebarStatus = () => Cookies.get(sidebarStatusKey);
export const setSidebarStatus = (sidebarStatus: string) => Cookies.set(sidebarStatusKey, sidebarStatus);

// User
const storeId = 'storeId';
export const getStoreId = () => Cookies.get(storeId);
export const setStoreId = (id: string) => Cookies.set(storeId, id);
export const removeStoreId = () => Cookies.remove(storeId);

// User
const tokenKey = 'token';
export const getToken = () => Cookies.get(tokenKey);
export const setToken = (token: string) => Cookies.set(tokenKey, token);
export const removeToken = () => Cookies.remove(tokenKey);

// userInfo
const userInfoKey = 'userInfo';
export const getUserInfo = () => Cookies.get(userInfoKey);
export const setUserInfo = (useInfor: Record<string, any> | string) => Cookies.set(userInfoKey, serializeCookieValue(useInfor));
export const removeUserInfo = () => Cookies.remove(userInfoKey);

// printinfo
const printKey = 'print';
export const getPrint = () => Cookies.get(printKey);
export const setPrint = (useInfor: Record<string, any> | string) => Cookies.set(printKey, serializeCookieValue(useInfor));
export const removePrint = () => Cookies.remove(printKey);

// 获取消息
const newData = 'new';
export const getNewData = () => Cookies.get(newData);
export const setNewData = (val: Record<string, any> | string) => Cookies.set(newData, serializeCookieValue(val));
