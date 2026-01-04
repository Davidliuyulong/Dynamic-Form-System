import { getRequest, postRequest, putRequest, postBodyRequest, getNoAuthRequest, postNoAuthRequest } from '@/libs/axios';

export const getArCommonArchiveMoreOne = (params) => {
    return getRequest('/arCommonArchiveMore/getOne', params)
}
export const getArCommonArchiveMoreList = (params) => {
    return getRequest('/arCommonArchiveMore/getByPage', params)
}
export const getArCommonArchiveMoreCount = (params) => {
    return getRequest('/arCommonArchiveMore/count', params)
}
export const addArCommonArchiveMore = (params) => {
    return postRequest('/arCommonArchiveMore/insert', params)
}
export const editArCommonArchiveMore = (params) => {
    return postRequest('/arCommonArchiveMore/update', params)
}
export const addOrEditArCommonArchiveMore = (params) => {
    return postRequest('/arCommonArchiveMore/insertOrUpdate', params)
}
export const deleteArCommonArchiveMore = (params) => {
    return postRequest('/arCommonArchiveMore/delByIds', params)
}