import { getRequest, postRequest, putRequest, postBodyRequest, getNoAuthRequest, postNoAuthRequest } from '@/libs/axios';

export const getArCommonArchiveItemOne = (params) => {
    return getRequest('/arCommonArchiveItem/getOne', params)
}
export const getArCommonArchiveItemList = (params) => {
    return getRequest('/arCommonArchiveItem/getByPage', params)
}
export const getArCommonArchiveItemCount = (params) => {
    return getRequest('/arCommonArchiveItem/count', params)
}
export const addArCommonArchiveItem = (params) => {
    return postRequest('/arCommonArchiveItem/insert', params)
}
export const editArCommonArchiveItem = (params) => {
    return postRequest('/arCommonArchiveItem/update', params)
}
export const addOrEditArCommonArchiveItem = (params) => {
    return postRequest('/arCommonArchiveItem/insertOrUpdate', params)
}
export const deleteArCommonArchiveItem = (params) => {
    return postRequest('/arCommonArchiveItem/delByIds', params)
}