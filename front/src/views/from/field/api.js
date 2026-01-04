import { getRequest, postRequest, putRequest, postBodyRequest, getNoAuthRequest, postNoAuthRequest } from '@/libs/axios';

export const getArCommonArchiveFieldOne = (params) => {
    return getRequest('/arCommonArchiveField/getOne', params)
}
export const getArCommonArchiveFieldList = (params) => {
    return getRequest('/arCommonArchiveField/getByPage', params)
}
export const getArCommonArchiveFieldCount = (params) => {
    return getRequest('/arCommonArchiveField/count', params)
}
export const addArCommonArchiveField = (params) => {
    return postRequest('/arCommonArchiveField/insert', params)
}
export const editArCommonArchiveField = (params) => {
    return postRequest('/arCommonArchiveField/update', params)
}
export const addOrEditArCommonArchiveField = (params) => {
    return postRequest('/arCommonArchiveField/insertOrUpdate', params)
}
export const deleteArCommonArchiveField = (params) => {
    return postRequest('/arCommonArchiveField/delByIds', params)
}