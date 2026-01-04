import { getRequest, postRequest, putRequest, postBodyRequest, getNoAuthRequest, postNoAuthRequest } from '@/libs/axios';

export const getAllArchiveInTree = (params) => {
    return getRequest('/arCommonArchive/getByAllSubInTreeByParentId/0', params)
}
export const addArCommonArchive = (params) => {
    return postRequest('/arCommonArchive/add', params)
}
export const editArCommonArchive = (params) => {
    return postRequest('/arCommonArchive/edit', params)
}
export const deleteArCommonArchive = (params) => {
    return postRequest('/arCommonArchive/delete', params)
}
export const getArchiveItemList = (params) => {
    return postRequest('/arCommonArchive/findArchiveItemList', params)
}
export const addArCommonArchiveItem = (params) => {
    return postRequest('/arCommonArchive/addArchiveItem', params)
}
export const editArCommonArchiveItem = (params) => {
    return postRequest('/arCommonArchive/editArchiveItem', params)
}
export const deleteArCommonArchiveItem = (params) => {
    return postRequest('/arCommonArchive/deleteArchiveItem', params)
}
export const getArchiveFieldList = (params) => {
    return postRequest('/arCommonArchive/findArchiveFieldList', params)
}
export const addArCommonArchiveField = (params) => {
    return postRequest('/arCommonArchive/addArchiveField', params)
}
export const editArCommonArchiveField = (params) => {
    return postRequest('/arCommonArchive/editArchiveField', params)
}
export const deleteArCommonArchiveField = (params) => {
    return postRequest('/arCommonArchive/deleteArchiveField', params)
}
export const makeArchiveFieldValue = (params) => {
    return postRequest('/arCommonArchive/makeArchiveFieldValue', params)
}
export const findArchiveValueList = (params) => {
    return postRequest('/arCommonArchive/findArchiveValueList', params)
}
export const editArchiveValueList = (params) => {
    return postRequest('/arCommonArchive/editArchiveValueList', params)
}
export const auditArchiveItem = (params) => {
    return postRequest('/arCommonArchive/auditArchiveItem', params)
}
export const disAuditArchiveItem = (params) => {
    return postRequest('/arCommonArchive/disAuditArchiveItem', params)
}
// 查询类型完整路径
export const getTypeLongPath = (params) => {
    return getRequest('/arCommonArchive/getTypeLongPath', params)
}
export const getWareList = (params) => {
    return getRequest('/adminAssetWare/getAll', params)
}