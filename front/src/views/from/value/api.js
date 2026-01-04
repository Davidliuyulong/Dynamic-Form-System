import { getRequest, postRequest, putRequest, postBodyRequest, getNoAuthRequest, postNoAuthRequest } from '@/libs/axios';

export const getArCommonArchiveValueOne = (params) => {
    return getRequest('/arCommonArchiveValue/getOne', params)
}
export const getArCommonArchiveValueList = (params) => {
    return getRequest('/arCommonArchiveValue/getByPage', params)
}
export const getArCommonArchiveValueCount = (params) => {
    return getRequest('/arCommonArchiveValue/count', params)
}
export const addArCommonArchiveValue = (params) => {
    return postRequest('/arCommonArchiveValue/insert', params)
}
export const editArCommonArchiveValue = (params) => {
    return postRequest('/arCommonArchiveValue/update', params)
}
export const addOrEditArCommonArchiveValue = (params) => {
    return postRequest('/arCommonArchiveValue/insertOrUpdate', params)
}
export const deleteArCommonArchiveValue = (params) => {
    return postRequest('/arCommonArchiveValue/delByIds', params)
}