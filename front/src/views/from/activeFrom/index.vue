<template>
<div class="search">
    <Card style="height:100%;" v-show="currView == 'index'">
        <Row :gutter="16" style="height:900px;">
            <Split v-model="split1">
                <div slot="left" class="demo-split-pane">
                    <Row class="buttonBox">
                        <Button @click="addByPar" type="primary" icon="md-add" ghost shape="circle" size="small" :disabled="!$route.meta.permTypes.includes('add')" class="smallButton">添加类型</Button>
                        <Button @click="addRoot" type="success" icon="md-add" ghost size="small" shape="circle" :disabled="!$route.meta.permTypes.includes('add')" class="smallButton">添加一级</Button>
                    </Row>
                    <Row class="buttonBox">
                        <Button @click="getParentList" size="small" type="warning" icon="md-refresh" ghost shape="circle" class="smallButton">刷新数据</Button>
                        <Button @click="editArCommonArchiveFx" size="small" type="info" icon="md-refresh" ghost shape="circle" :disabled="!$route.meta.permTypes.includes('add')" class="smallButton">编辑类型</Button>
                    </Row>
                    <Row class="buttonBox">
                        <Button @click="deleteArCommonArchiveFx" size="small" type="error" icon="md-trash" ghost shape="circle" :disabled="!$route.meta.permTypes.includes('add')" class="smallButton">删除类型</Button>
                        <Button @click="addElseField" size="small" type="success" icon="ios-add" ghost shape="circle" :disabled="!$route.meta.permTypes.includes('upload')" class="smallButton">额外字段</Button>
                    </Row>
                    <Row>
                        <Card style="width:100%;">
                            <Tree ref="tree" :data="archiveData" loading :load-data="loadData" @on-select-change="selectTree" contextmenu></Tree>
                        </Card>
                    </Row>
                </div>
                <div slot="right" class="demo-split-pane">
                    <Card style="marginBottom:16px;" :style="{minHeight:minHeight}">
                        <Row :gutter="16">
                            <Form ref="searchForm" :model="searchForm" inline :label-width="0" v-show="selectTreeItem.title!=''">
                                <Form-item label="">
                                    <Input type="text" v-model="itemSearchForm.title" placeholder="请查询文件名称" clearable style="width: 200px" />
                                </Form-item>
                                <Form-item label="">
                                    <Button @click="getArchiveItemListFx" size="small" type="warning" icon="md-refresh" ghost shape="circle">查询档案</Button>
                                    <Button @click="addArchiveItemFx" type="primary" icon="md-add" ghost shape="circle" size="small" style="margin-left: 5px;">添加档案</Button>
                                </Form-item>
                                <Form-item label="">
                                    表高
                                    <InputNumber max="1000" min="1" v-model="itemTableMaxHeight" style="width: 60px" />
                                </Form-item>
                                <Form-item label="">
                                    <span style="font-size: 16px;color: #ff9900;font-weight: 550;">当前选择：{{selectTreeItem.title}}({{selectTreeItem.numberHeader}})【{{selectTreeItem.conLevel}},{{selectTreeItem.saveTime}}】</span>
                                </Form-item>
                            </Form>
                        </Row>
                        <Row :gutter="16">
                            <Col span="24">
                            <Table :max-height="itemTableMaxHeight" :loading="itemLoading" border :columns="itemColumns" :data="itemList" ref="table" sortable="custom" @on-row-click="fieldRowClick" :row-class-name="rowClassNmae"></Table>
                            </Col>
                        </Row>
                        <Row type="flex" justify="end" class="page">
                            <Page :current="itemSearchForm.pageNumber" :total="itemTotal" :page-size="itemSearchForm.pageSize" @on-change="changePage" @on-page-size-change="changePageSize" :page-size-opts="[5,10,20]" size="small" show-total show-elevator show-sizer></Page>
                        </Row>
                    </Card>
                    <Tabs type="card">
                        <TabPane label="额外字段" icon="logo-windows" name="a">
                            <Card>
                                <Row v-show="selectFieldItem.id==''">
                                    <div style="margin:0 auto;">
                                        <div class="error404-body-con-title">4<span>
                                                <Icon type="ios-navigate-outline"></Icon>
                                            </span>4</div>
                                        <p class="error404-body-con-message">请选择上方档案文件，查询额外信息</p>
                                    </div>
                                </Row>
                                <Row v-show="selectFieldItem.id!=''&&archiveValueList.length == 0">
                                    <div style="margin:0 auto;">
                                        <div class="error404-body-con-title">1<span>
                                                <Icon type="ios-navigate-outline"></Icon>
                                            </span>1</div>
                                        <p class="error404-body-con-message">该文件没有额外字段，请先添加</p>
                                    </div>
                                </Row>
                                <Row v-show="selectFieldItem.id!=''&&archiveValueList.length > 0">
                                    <Button type="success" @click="archiveFieldValueEditFlag=!archiveFieldValueEditFlag" v-show="archiveFieldValueEditFlag">开始编辑</Button>
                                    <Button type="warning" @click="archiveFieldValueEditFlag=!archiveFieldValueEditFlag" v-show="!archiveFieldValueEditFlag">退出编辑</Button>
                                    <Form ref="searchForm" :model="searchValueForm" inline :label-width="100">
                                        <Form-item v-for="(item,index) in archiveValueList" :key="index" :label="item.title">
                                            <Select v-if="item.specialType=='select'" @on-change="changeArchiveValue(item)" v-model="item.value" :disabled="archiveFieldValueEditFlag||selectFieldItem.hasBan||!$route.meta.permTypes.includes('edit')" :placeholder="item.remark" clearable style="width:400px">
                                                <Option v-for="(itemm,indexx) in item.specialList" :value="itemm" :key="indexx">{{ itemm }}</Option>
                                            </Select>
                                            <InputNumber v-else-if="item.specialType=='number'" @on-blur="changeArchiveValue(item)" :max="1000000" :min="-1000000" v-model="item.value" :disabled="archiveFieldValueEditFlag||selectFieldItem.hasBan||!$route.meta.permTypes.includes('edit')" :placeholder="item.remark" clearable style="width:400px"></InputNumber>
                                            <DatePicker v-else-if="item.specialType=='date'" v-model="tempspecialDate" @on-change="changeSpecialDateValue(item)" format="yyyy-MM-dd" :placeholder="item.value" :disabled="archiveFieldValueEditFlag||selectFieldItem.hasBan||!$route.meta.permTypes.includes('edit')" style="width: 400px"></DatePicker>
                                            <Input type="text" v-else @on-blur="changeArchiveValue(item)" :disabled="archiveFieldValueEditFlag||selectFieldItem.hasBan||!$route.meta.permTypes.includes('edit')" v-model="item.value" :placeholder="item.remark" clearable style="width: 400px" />
                                        </Form-item>
                                    </Form>
                                </Row>
                            </Card>
                        </TabPane>
                    </Tabs>
                </div>
            </Split>
        </Row>
    </Card>
    <!-- 添加编辑档案类型 -->
    <Modal draggable="false" :title="modalTitle" v-model="modalVisible" :closable="false" :mask-closable="false" :width="800">
        <Form ref="formAdd" :model="formAdd" :label-width="120">
            <div v-if="showParent">
                <FormItem label="上级类型：">{{selectTreeItem.title}}</FormItem>
            </div>
            <FormItem label="档案类型名称" prop="title">
                <Input v-model="formAdd.title" />
            </FormItem>
            <FormItem label="档案编号前缀" prop="numberHeader">
                <Input v-model="formAdd.numberHeader" />
            </FormItem>
            <FormItem label="排序值" prop="sortOrder">
                <InputNumber :max="1000" :min="0" v-model="formAdd.sortOrder"></InputNumber>
            </FormItem>
            <FormItem label="档案受控等级" prop="conLevel">
                <Select v-model="formAdd.conLevel" clearable style="width: 100%" placeholder="请选择档案受控等级">
                    <Option value="机密类（1）级">机密类（1）级</Option>
                    <Option value="重要类（2）级">重要类（2）级</Option>
                    <Option value="普通类（3）级">普通类（3）级</Option>
                </Select>
            </FormItem>
            <FormItem label="档案保存时间" prop="saveTime">
                <Select v-model="formAdd.saveTime" clearable style="width: 100%" placeholder="请选择档案受控等级">
                    <Option value="永久">永久</Option>
                    <Option value="长期10年">长期10年</Option>
                    <Option value="长期5年">长期5年</Option>
                    <Option value="短期">短期</Option>
                </Select>
            </FormItem>
        </Form>
        <div slot="footer">
            <Button type="text" @click="modalVisible = false">取消</Button>
            <Button type="primary" :loading="submitLoading" @click="submitAdd">提交</Button>
        </div>
    </Modal>
    <!-- 添加编辑档案文件 -->
    <Modal draggable :title="modalItemTitle" v-model="modalItemVisible" :closable="false" :mask="false" :width="1200">
        <Form ref="formItemAdd" :model="formItemAdd" :label-width="120" :rules="formValidate">
            <Row :gutter="16">
                <Col span="12">
                <FormItem label="所属档案类型：">
                    {{longPathStr}}
                    <Poptip transfer trigger="click" placement="right" title="修改档案类型" width="250">
                        <Button type="success" ghost size="small" icon="md-brush">修改类型</Button>
                        <div slot="content">
                            <div class="dep-tree-bar">
                                <Tree :data="archiveData" select-node @on-select-change="selectTree2" :multiple="false"></Tree>
                                <Spin size="large" fix v-if="depLoading"></Spin>
                            </div>
                        </div>
                    </Poptip>
                </FormItem>
                </Col>
                <Col span="12">
                <FormItem label="档案编号">
                    <Input :disabled="!addOreditArchiveFlag" v-model="formItemAdd.archiveNumber" placeholder="添加成功后自动生成档案编号..." />
                </FormItem>
                </Col>
                <Col span="12">
                <FormItem label="文件名称">
                    <Input v-model="formItemAdd.title" placeholder="请输入档案名称..." maxlength="240" show-word-limit />
                </FormItem>
                </Col>
                <Col span="12">
                <FormItem label="文件">
                    <upload-pic-input readonly v-model="formItemAdd.ipAddress" accept=".pdf,.xlsx,.xls,.docx,.doc,.png,.jpg,.jpeg,.bmp,.zip" placeholder="请上传档案文件..."></upload-pic-input>
                </FormItem>
                </Col>
                <Col span="12">
                <FormItem label="排序值">
                    <InputNumber :max="1000" :min="0" v-model="formItemAdd.sortOrder"></InputNumber>
                </FormItem>
                </Col>
            </Row>
        </Form>
        <div slot="footer">
            <Button type="text" @click="modalItemVisible = false">关闭</Button>
            <Button type="primary" :loading="submitLoading" @click="submitItemAdd">提交</Button>
        </div>
    </Modal>
    <!-- 添加编辑档案额外字段 -->
    <Modal draggable="false" :title="modalFieldTitle" v-model="modalFieldVisible" :closable="false" :mask-closable="false" :width="80" :z-index="zIndex">
        <Form ref="formFieldAdd" :model="formFieldAdd" :label-width="120">
            <Row>
                <Button @click="addArchiveField" type="primary">增加</Button>
                <Button @click="makeArchiveFieldValueFx" :loading="makeArchiveFieldValueLoading" type="success">应用全部档案</Button>
            </Row>
            <Row>
                <Table :loading="fieldLoading" border :columns="fieldColumns" :data="archiveFieldList" sortable="custom"></Table>
            </Row>
            <Row>
                <div slot="footer">
                    <Button type="text" @click="modalFieldVisible = false">关闭</Button>
                </div>
            </Row>
        </Form>
    </Modal>
</div>
</template>

<script>
import {
    getAllArchiveInTree,
    addArCommonArchive,
    editArCommonArchive,
    deleteArCommonArchive,
    getArchiveItemList,
    addArCommonArchiveItem,
    editArCommonArchiveItem,
    deleteArCommonArchiveItem,
    getArchiveFieldList,
    addArCommonArchiveField,
    editArCommonArchiveField,
    deleteArCommonArchiveField,
    makeArchiveFieldValue,
    findArchiveValueList,
    editArchiveValueList,
    auditArchiveItem,
    disAuditArchiveItem,
    getTypeLongPath
} from "./api.js";
import uploadPicInput from "@/views/template/upload-file-input";
import dict from "@/views/template/dict";
export default {
    name: "single-window",
    components: {
        uploadPicInput,
        dict
    },
    data() {
        return {
            currView: "index",
            addPay1Modal: false,
            addPay1ModalFullscreen: false,
            addPay2Modal: false,
            split1: 0.2,
            longPathStr: "",
            archiveFieldValueEditFlag: true,
            makeArchiveFieldValueLoading: false,
            zIndex: 800,
            fieldLoading: false,
            modalFieldTitle: "",
            modalFieldVisible: false,
            modalItemTitle: "",
            modalItemVisible: false,
            tempAddContractDate1: "",
            tempAddContractDate2: "",
            tempAddContractDate3: "",
            tempAddRemindTime: "",
            formItemAdd: {
                extendType: "",
                archiveNumber: "",
                userOne: "",
                userTwo: "",
                title: "",
                remark: "",
                money: 0,
                ipAddress: "",
                ipAddress2: "",
                ipAddress3: "",
                contractDate1: "",
                contractDate2: "",
                contractDate3: "",
                remindTime: "",
                archWarehouse: '默认仓库',
                archAddress: "",
                archPage: "",
                status: "",
                sortOrder: 0
            },
            addPayForm: {
                date: "",
                type: "",
                typeItem: "",
                reason: "",
                number: 0,
                userName: "",
                openHu: "",
                yhzh: "",
                rise: "",
                callTime: ""
            },
            tempAddPayFormType: [],
            tempAddPayFormDate: "",
            tempAddPayFormCallTime: "",
            itemTableMaxHeight: 300,
            itemLoading: false,
            itemList: [],
            itemTotal: 0,
            minHeight: 200,
            minHeight2: 500,
            itemSearchForm: {
                pageNumber: 1,
                pageSize: 5,
                sort: "createTime",
                order: "desc",
                title: ""
            },
            fieldColumns: [{
                    title: "序号",
                    width: 85,
                    align: "center",
                    render: (h, params) => {
                        return h(
                            "span",
                            params.index +
                            (this.itemSearchForm.pageNumber - 1) * this.itemSearchForm.pageSize +
                            1
                        );
                    },
                },
                {
                    title: "字段标题",
                    key: "title",
                    minWidth: 200,
                    align: "center",
                    render: (h, params) => {
                        var that = this;
                        return h("div", [
                            h("Input", {
                                props: {
                                    value: params.row.title
                                },
                                on: {
                                    "on-blur": function () {
                                        that.editFieldFx(params.row);
                                    },
                                    input: (e) => {
                                        params.row.title = e;
                                    },
                                },
                            }),
                        ]);
                    },
                },
                {
                    title: "字段备注",
                    key: "remark",
                    minWidth: 300,
                    align: "center",
                    render: (h, params) => {
                        var that = this;
                        return h("div", [
                            h("Input", {
                                props: {
                                    value: params.row.remark
                                },
                                on: {
                                    "on-blur": function () {
                                        that.editFieldFx(params.row);
                                    },
                                    input: (e) => {
                                        params.row.remark = e;
                                    },
                                },
                            }),
                        ]);
                    },
                },
                {
                    title: "排序值",
                    key: "sortOrder",
                    minWidth: 150,
                    align: "center",
                    render: (h, params) => {
                        var that = this;
                        return h("div", [
                            h("InputNumber", {
                                props: {
                                    value: params.row.sortOrder,
                                    max: 100,
                                    min: 0
                                },
                                on: {
                                    "on-blur": function () {
                                        that.editFieldFx(params.row);
                                    },
                                    input: (e) => {
                                        params.row.sortOrder = e;
                                    },
                                },
                            }),
                        ]);
                    },
                },
                {
                    title: "字段类型",
                    key: "specialType",
                    minWidth: 150,
                    align: "center",
                    render: (h, params) => {
                        var that = this;
                        return h(
                            "Select", {
                                props: {
                                    value: params.row.specialType,
                                    transfer: true,
                                },
                                on: {
                                    "on-change": (v) => {
                                        this.editFieldFxSelect(params.row, v);
                                    },
                                },
                            },
                            [
                                h(
                                    "Option", {
                                        props: {
                                            value: 'input',
                                        },
                                    },
                                    "输入框"
                                ),
                                h(
                                    "Option", {
                                        props: {
                                            value: 'number',
                                        },
                                    },
                                    "数字输入框"
                                ),
                                h(
                                    "Option", {
                                        props: {
                                            value: 'date',
                                        },
                                    },
                                    "日期选择框"
                                ),
                                h(
                                    "Option", {
                                        props: {
                                            value: 'select',
                                        },
                                    },
                                    "选择下拉框"
                                )
                            ]
                        );
                    },
                },
                {
                    title: "类型补充值",
                    key: "specialRemark",
                    minWidth: 200,
                    align: "center",
                    render: (h, params) => {
                        var that = this;
                        return h("div", [
                            h("Input", {
                                props: {
                                    value: params.row.specialRemark,
                                    disabled: params.row.specialType != 'select'
                                },
                                on: {
                                    "on-blur": function () {
                                        that.editFieldFx(params.row);
                                    },
                                    input: (e) => {
                                        params.row.specialRemark = e;
                                    },
                                },
                            }),
                        ]);
                    },
                },
                {
                    title: "删除",
                    key: "action",
                    align: "center",
                    width: 200,
                    render: (h, params) => {
                        return h("div", [
                            h(
                                "Button", {
                                    props: {
                                        type: "error",
                                        size: "small",
                                        ghost: true,
                                        icon: "md-trash"
                                    },
                                    on: {
                                        click: () => {
                                            this.deleteFieldFx(params.row);
                                        }
                                    }
                                },
                                "删除"
                            )
                        ]);
                    }
                }
            ],
            itemColumns: [{
                    title: "序号",
                    width: 85,
                    align: "center",
                    fixed: "left",
                    sortType: true,
                    render: (h, params) => {
                        return h(
                            "span",
                            params.index +
                            (this.itemSearchForm.pageNumber - 1) * this.itemSearchForm.pageSize +
                            1
                        );
                    },
                },
                {
                    title: "类型",
                    key: "type1",
                    width: 130,
                    align: "center",
                    tooltip: true
                },
                {
                    title: "分类",
                    key: "type2",
                    width: 130,
                    align: "center",
                    tooltip: true
                },
                {
                    title: "档案编号",
                    key: "archiveNumber",
                    width: 200,
                    align: "center",
                    tooltip: true,
                },
                {
                    title: "档案名称",
                    key: "title",
                    minWidth: 360,
                    align: "center",
                    tooltip: true,
                },
                {
                    title: "文件链接",
                    key: "ipAddress",
                    width: 120,
                    align: "center",
                    tooltip: true,
                    render: (h, params) => {
                        var that = this;
                        if (params.row.ipAddress != undefined && params.row.ipAddress != "" && params.row.ipAddress != "null") {
                            return h("img", {
                                attrs: {
                                    src: require("@/assets/pdf.png"),
                                },
                                style: {
                                    cursor: "zoom-in",
                                    width: "20px",
                                    margin: "10px 0",
                                    "object-fit": "contain",
                                },
                                on: {
                                    click: () => {
                                        if (that.$route.meta.permTypes && that.$route.meta.permTypes.includes("other")) {
                                            window.open(params.row.ipAddress + "?preview=true");
                                            that.showFile2(params.row);
                                        } else {
                                            that.$Message.warning("您无权限预览");
                                        }
                                    },
                                },
                            });
                        } else {
                            return h("div", [
                                h(
                                    "span", {
                                        style: {
                                            color: "#ff9900",
                                        },
                                    },
                                    "未上传"
                                ),
                            ]);
                        }
                    }
                },
                {
                    title: "复核情况",
                    key: "hasBan",
                    align: "center",
                    width: 120,
                    tooltip: true,
                    render: (h, params) => {
                        if (params.row.hasBan == false) {
                            return h("div", [
                                h(
                                    "span", {
                                        style: {
                                            color: "#3CB371",
                                        },
                                    },
                                    "未复核"
                                ),
                            ]);
                        } else {
                            return h("div", [
                                h(
                                    "span", {
                                        style: {
                                            color: "#ff9900",
                                        },
                                    },
                                    "已经复核"
                                ),
                            ]);
                        }
                    },
                },
                {
                    title: "档案员",
                    key: "filerName",
                    width: 120,
                    align: "center",
                    tooltip: true,
                    render: (h, params) => {
                        return h(
                            "Tooltip", {
                                props: {
                                    placement: "top",
                                    content: "工号 " + params.row.filerNumber,
                                },
                            },
                            [
                                h(
                                    "Tag", {
                                        style: {
                                            "margin-right": "8px",
                                        },
                                        props: {
                                            type: "border",
                                        },
                                    },
                                    params.row.filerName
                                ),
                            ]
                        );
                    },
                },
                {
                    title: "建档时间",
                    key: "filerTime",
                    width: 180,
                    align: "center",
                    tooltip: true,
                },
                {
                    title: "修改时间",
                    key: "updateTime",
                    width: 180,
                    align: "center",
                    tooltip: true,
                },
                {
                    title: "修改者",
                    key: "updateBy",
                    width: 100,
                    align: "center",
                    tooltip: true,
                },
                {
                    title: "审核",
                    key: "action",
                    align: "center",
                    fixed: "right",
                    width: 100,
                    render: (h, params) => {
                        var that = this;
                        if (params.row.hasBan == false) {
                            return h("div", [
                                h(
                                    "Button", {
                                        props: {
                                            type: "warning",
                                            size: "small",
                                            ghost: true,
                                            icon: "ios-create-outline",
                                            disabled: !(that.$route.meta.permTypes && that.$route.meta.permTypes.includes("enable"))
                                        },
                                        style: {
                                            marginRight: "5px"
                                        },
                                        on: {
                                            click: () => {
                                                this.auditArchiveItemFx(params.row);
                                            }
                                        }
                                    },
                                    "复核"
                                )
                            ]);
                        } else {
                            return h("div", [
                                h(
                                    "Button", {
                                        props: {
                                            type: "error",
                                            size: "small",
                                            ghost: true,
                                            icon: "ios-create-outline",
                                            disabled: !(that.$route.meta.permTypes && that.$route.meta.permTypes.includes("disable"))
                                        },
                                        style: {
                                            marginRight: "5px"
                                        },
                                        on: {
                                            click: () => {
                                                this.disAuditArchiveItemFx(params.row);
                                            }
                                        }
                                    },
                                    "解除复核"
                                )
                            ]);
                        }

                    }
                },
                {
                    title: "操作",
                    key: "action",
                    align: "center",
                    fixed: "right",
                    width: 200,
                    render: (h, params) => {
                        var that = this;
                        return h("div", [
                            h(
                                "Button", {
                                    props: {
                                        type: "primary",
                                        size: "small",
                                        ghost: true,
                                        icon: "ios-create-outline",
                                        disabled: params.row.hasBan || !(that.$route.meta.permTypes && that.$route.meta.permTypes.includes("edit"))
                                    },
                                    style: {
                                        marginRight: "5px"
                                    },
                                    on: {
                                        click: () => {
                                            this.editArchiveItemFx(params.row);
                                        }
                                    }
                                },
                                "编辑"
                            ),
                            h(
                                "Button", {
                                    props: {
                                        type: "error",
                                        size: "small",
                                        ghost: true,
                                        icon: "md-trash",
                                        disabled: params.row.hasBan || !(that.$route.meta.permTypes && that.$route.meta.permTypes.includes("delete"))
                                    },
                                    on: {
                                        click: () => {
                                            this.deleteArchiveItemFx(params.row);
                                        }
                                    }
                                },
                                "删除"
                            )
                        ]);
                    }
                }
            ],
            archiveData: [],
            modalTitle: "",
            selectTreeItem: {
                title: "",
                extendType: ''
            },
            formAdd: {
                title: "",
                numberHeader: "",
                sortOrder: 0,
                conLevel: "普通类（3）级",
                saveTime: "短期"
            },
            // 添加档案类型窗体是否展示
            modalVisible: false,
            // 添加档案类型按钮加载状态
            submitLoading: false,
            showParent: false,
            addOreditArchiveFlag: false,
            formValidate: {
                title: [{
                    required: true,
                    message: '档案名称不能为空',
                    trigger: 'blur'
                }],
                ipAddress: [{
                    required: true,
                    message: '请上传文件',
                    trigger: 'blur'
                }],
            },
            archiveFieldList: [],
            selectFieldItem: {
                id: ''
            },
            selectRow: {
                id: ''
            },
            archiveValueList: [],
            tempspecialDate: ''
        };
    },
    methods: {
        init() {
            this.getParentList();
        },
        changeAddContractDate1(e) {
            this.formItemAdd.contractDate1 = e;
        },
        changeAddContractDate2(e) {
            this.formItemAdd.contractDate2 = e;
            this.changeAddStatus();
        },
        changeAddContractDate3(e) {
            this.formItemAdd.contractDate3 = e;
            this.changeAddStatus();
        },
        changeAddStatus() {
            if (this.formItemAdd.contractDate3 == "" || this.formItemAdd.contractDate2 == "") {
                return;
            }
            var dete1 = new Date(this.formItemAdd.contractDate3);
            var dete2 = new Date(this.formItemAdd.contractDate2);
            var dete3 = new Date();
            if (dete3.getTime() < dete2.getTime() && dete3.getTime() > dete1.getTime()) {
                this.formItemAdd.status = "有效";
            } else {
                this.formItemAdd.status = "失效";
            }
        },
        changeAddRemindTime(e) {
            this.formItemAdd.remindTime = e;
        },
        changeSpecialDateValue(e) {
            var that = this;
            editArchiveValueList({
                id: e.id,
                value: that.dateFormat("YYYY-mm-dd", that.tempspecialDate)
            }).then(res => {
                if (res.success) {
                    this.$Message.success("保存成功");
                }
            })
        },
        dateFormat(fmt, date) {
            let ret;
            const opt = {
                "Y+": date.getFullYear().toString(), // 年
                "m+": (date.getMonth() + 1).toString(), // 月
                "d+": date.getDate().toString(), // 日
                "H+": date.getHours().toString(), // 时
                "M+": date.getMinutes().toString(), // 分
                "S+": date.getSeconds().toString() // 秒
                // 有其他格式化字符需求可以继续添加，必须转化成字符串
            };
            for (let k in opt) {
                ret = new RegExp("(" + k + ")").exec(fmt);
                if (ret) {
                    fmt = fmt.replace(ret[1], (ret[1].length == 1) ? (opt[k]) : (opt[k].padStart(ret[1].length, "0")))
                };
            };
            return fmt;
        },
        // D - 修改额外字段值
        changeArchiveValue(e) {
            if (e.value != undefined) {
                editArchiveValueList({
                    id: e.id,
                    value: e.value
                }).then(res => {
                    if (res.success) {
                        this.$Message.success("保存成功");
                    }
                })
            }
        },
        // D - 点击档案文件事件
        fieldRowClick(e) {
            if (this.selectFieldItem.id != e.id) {
                this.selectFieldItem = e;
                this.findArchiveValueListFx();
                this.selectRow = e;
            } else {
                this.selectFieldItem = {
                    id: ''
                };
                this.archiveValueList = [];
                this.selectRow = {
                    id: ''
                };
            }
            this.tempspecialDate = "";
        },
        // D - 查询档案文件的额外字段值
        findArchiveValueListFx() {
            var that = this;
            findArchiveValueList({
                itemId: that.selectFieldItem.id
            }).then(res => {
                that.archiveValueList = res.result;
            })
        },
        // D - 应用档案额外字段
        makeArchiveFieldValueFx() {
            var that = this;
            that.makeArchiveFieldValueLoading = true;
            makeArchiveFieldValue({
                typeId: that.selectTreeItem.id
            }).then(res => {
                if (res.success) {
                    that.makeArchiveFieldValueLoading = false;
                    that.findArchiveValueListFx();
                    this.$Message.success("应用成功");
                }
            })
        },
        // C - 增加档案额外字段
        addArchiveField() {
            var that = this;
            addArCommonArchiveField({
                typeId: this.selectTreeItem.id
            }).then(res => {
                if (res.success) {
                    that.getArchiveFieldListFx();
                }
            })
        },
        // C - 编辑档案额外字段
        editFieldFx(e) {
            editArCommonArchiveField({
                id: e.id,
                title: e.title,
                remark: e.remark,
                sortOrder: e.sortOrder,
                type: e.specialType,
                typeValue: e.specialRemark
            }).then(res => {
                if (res.success) {
                    this.$Message.success("编辑成功");
                }
            })
        },
        // C - 编辑档案额外字段类型
        editFieldFxSelect(e, v) {
            e.specialType = v;
            editArCommonArchiveField({
                id: e.id,
                title: e.title,
                remark: e.remark,
                sortOrder: e.sortOrder,
                type: v,
                typeValue: e.specialRemark
            }).then(res => {
                if (res.success) {
                    this.$Message.success("类型编辑成功");
                }
            })
        },
        // C - 删除档案额外字段
        deleteFieldFx(e) {
            var that = this;
            this.$Modal.confirm({
                title: "再次确认",
                content: "确认删除档案额外字段 " + e.title + " ?",
                loading: true,
                onOk: () => {
                    this.$Modal.remove();
                    deleteArCommonArchiveField({
                        id: e.id
                    }).then(res => {
                        if (res.success) {
                            that.getArchiveFieldListFx();
                            this.$Message.success("删除成功");
                        }
                    })
                }
            });
        },
        // C - 打开档案额外字段窗口
        addElseField() {
            if (this.selectTreeItem.title == '') {
                this.$Message.warning("请先选择待添加的档案类型");
                return;
            }
            this.getArchiveFieldListFx();
            this.modalFieldTitle = this.selectTreeItem.title + " 额外字段";
            this.modalFieldVisible = true;
        },
        // C - 获取档案额外字段
        getArchiveFieldListFx() {
            var that = this;
            that.fieldLoading = true;
            getArchiveFieldList({
                typeId: that.selectTreeItem.id
            }).then(res => {
                if (res.success) {
                    that.fieldLoading = false;
                    that.archiveFieldList = res.result;
                }
            })
        },
        // B - 打开编辑档案文件窗口
        editArchiveItemFx(e) {
            this.formItemAdd = e;
            this.tempAddContractDate1 = e.contractDate1;
            this.tempAddContractDate2 = e.contractDate2;
            this.tempAddRemindTime = e.remindTime;
            this.modalItemTitle = "编辑 " + e.title + " 档案文件";
            this.addOreditArchiveFlag = true;
            this.getTypeLongPathFx();
            this.modalItemVisible = true;
        },
        // B - 打开添加档案文件窗口
        addArchiveItemFx() {
            this.formItemAdd = {
                extendType: this.selectTreeItem.id,
                archiveNumber: "",
                userOne: "",
                userTwo: "",
                title: "",
                remark: "",
                money: 0,
                ipAddress: "",
                ipAddress2: "",
                ipAddress3: "",
                contractDate1: "",
                contractDate2: "",
                remindTime: "",
                archWarehouse: '默认仓库',
                archAddress: "",
                archPage: "",
                status: "",
                sortOrder: 0
            }
            this.addOreditArchiveFlag = false;
            this.modalItemTitle = "添加档案文件";
            this.getTypeLongPathFx();
            this.modalItemVisible = true;
        },
        // 查询类型完整路径
        getTypeLongPathFx() {
            var that = this;
            getTypeLongPath({
                id: that.selectTreeItem.id
            }).then(res => {
                if (res.success) {
                    that.longPathStr = res.result;
                }
            })
        },
        // B - 删除档案文件
        deleteArchiveItemFx(e) {
            var that = this;
            this.$Modal.confirm({
                title: "再次确认",
                content: "确认删除档案 " + e.title + " ?",
                loading: true,
                onOk: () => {
                    this.$Modal.remove();
                    deleteArCommonArchiveItem({
                        id: e.id
                    }).then(res => {
                        if (res.success) {
                            that.getArchiveItemListFx();
                            this.$Message.success("删除成功");
                        } else {
                            this.$Message.warning("删除失败");
                        }
                    })
                }
            });
        },
        // B - 复核档案文件
        auditArchiveItemFx(e) {
            var that = this;
            this.$Modal.confirm({
                title: "再次确认",
                content: "确认复核档案 " + e.title + " ?",
                loading: true,
                onOk: () => {
                    this.$Modal.remove();
                    auditArchiveItem({
                        id: e.id
                    }).then(res => {
                        if (res.success) {
                            that.getArchiveItemListFx();
                            this.$Message.success("复核成功");
                        } else {
                            this.$Message.error("复核失败");
                        }
                    })
                }
            });
        },
        // B - 复核档案文件
        disAuditArchiveItemFx(e) {
            var that = this;
            this.$Modal.confirm({
                title: "再次确认",
                content: "确认解除复核档案 " + e.title + " ?",
                loading: true,
                onOk: () => {
                    this.$Modal.remove();
                    disAuditArchiveItem({
                        id: e.id
                    }).then(res => {
                        if (res.success) {
                            that.getArchiveItemListFx();
                            this.$Message.success("解除复核成功");
                        } else {
                            this.$Message.error("解除复核失败");
                        }
                    })
                }
            });
        },
        // B - 查询档案类型下的文件
        getArchiveItemListFx() {
            var that = this;
            if (this.selectTreeItem.title == '') {
                that.itemList = [];
                that.itemTotal = 0;
            } else {
                this.itemLoading = true;
                getArchiveItemList(this.itemSearchForm).then(res => {
                    if (res.success) {
                        that.itemLoading = false;
                        that.itemList = res.result.records;
                        that.itemTotal = res.result.total;
                    }
                })
            }
        },
        // A - 编辑档案类型事件
        editArCommonArchiveFx() {
            if (this.selectTreeItem.title == '') {
                this.$Message.warning("请先选择待编辑的档案类型");
                return;
            }
            this.addOreditArchiveFlag = true;
            this.modalTitle = "编辑档案类型";
            this.showParent = false;
            this.formAdd = this.selectTreeItem;
            this.modalVisible = true;
        },
        // A - 删除档案类型事件
        deleteArCommonArchiveFx() {
            if (this.selectTreeItem.title == '') {
                this.$Message.warning("请先选择一个档案类型");
                return;
            }
            var that = this;
            this.$Modal.confirm({
                title: "再次确认",
                content: "确认删除档案类型 " + that.selectTreeItem.title + " ?",
                loading: true,
                onOk: () => {
                    this.$Modal.remove();
                    deleteArCommonArchive({
                        id: that.selectTreeItem.id
                    }).then(res => {
                        if (res.success) {
                            that.getParentList();
                            this.$Message.success("删除成功");
                        } else {
                            this.$Message.warning("删除失败");
                        }
                    })
                }
            });
        },
        selectTree2(e, v) {
            var that = this;
            that.newSelectItemId = v.id;
            getTypeLongPath({
                id: v.id
            }).then(res => {
                if (res.success) {
                    that.longPathStr = res.result;
                }
            })
        },
        // A - 鼠标点击类型标题事件
        selectTree(e) {
            if (e.length > 0) {
                this.selectTreeItem = e[0];
                this.itemSearchForm.extendType = e[0].id;
                this.getArchiveItemListFx();
                // 文件额外信息取消
                this.selectFieldItem = {
                    id: ''
                };
                this.archiveValueList = [];
                this.selectRow = {
                    id: ''
                };
            } else {
                this.selectTreeItem = {
                    title: ''
                };
                this.itemList = [];
            }
        },
        // A - 打开添加档案类型窗口
        addByPar() {
            if (this.selectTreeItem.title == '') {
                this.$Message.warning("请先选择一个父类型");
                return;
            }
            this.addOreditArchiveFlag = false;
            this.modalTitle = "添加档案类型";
            this.showParent = true;
            this.formAdd = {
                parentId: this.selectTreeItem.id,
                sortOrder: 0,
                status: 0,
                title: "",
                numberHeader: "",
                sortOrder: 0,
                conLevel: "普通类（3）级",
                saveTime: "短期"
            };
            this.modalVisible = true;
        },
        // A - 打开添加一级档案类型窗口
        addRoot() {
            this.modalTitle = "添加一级档案类型";
            this.showParent = false;
            this.formAdd = {
                parentId: 0,
                sortOrder: 0,
                status: 0,
                title: "",
                numberHeader: "",
                sortOrder: 0,
                conLevel: "普通类（3）级",
                saveTime: "短期"
            };
            this.modalVisible = true;
        },
        // A - 添加一级档案类型
        submitAdd() {
            var that = this;
            this.submitLoading = true;
            if (this.addOreditArchiveFlag) {
                delete that.formAdd.updateTime;
                delete that.formAdd.children;
                delete that.formAdd.parentTitle;
                editArCommonArchive(that.formAdd).then(res => {
                    this.submitLoading = false;
                    if (res.success) {
                        this.$Message.success("编辑成功");
                        that.getParentList();
                        that.modalVisible = false;
                    }
                });
            } else {
                addArCommonArchive(that.formAdd).then(res => {
                    this.submitLoading = false;
                    if (res.success) {
                        this.$Message.success("添加成功");
                        that.getParentList();
                        that.modalVisible = false;
                    }
                });
            }
        },
        // A - 添加编辑档案文件
        submitItemAdd() {
            var that = this;
            if (that.newSelectItemId != undefined && that.newSelectItemId != "") {
                that.formItemAdd.extendType = that.newSelectItemId;
            }
            if (this.addOreditArchiveFlag) {
                delete that.formItemAdd.updateTime;
                editArCommonArchiveItem(that.formItemAdd).then(res => {
                    if (res.success) {
                        this.$Message.success("编辑成功");
                        if (that.newSelectItemId != undefined && that.newSelectItemId != "") {
                            that.itemSearchForm.extendType = that.newSelectItemId;
                        }
                        that.getArchiveItemListFx();
                        that.modalItemVisible = false;
                        that.newSelectItemId = "";
                    }
                })
            } else {
                addArCommonArchiveItem(that.formItemAdd).then(res => {
                    if (res.success) {
                        this.$Message.success("添加成功");
                        if (that.newSelectItemId != undefined && that.newSelectItemId != "") {
                            that.itemSearchForm.extendType = that.newSelectItemId;
                        }
                        that.getArchiveItemListFx();
                        that.modalItemVisible = false;
                        that.newSelectItemId = "";
                    }
                })
            }
        },
        // A - 查询顶部档案类型数据
        getParentList() {
            var that = this;
            this.loading = true;
            getAllArchiveInTree().then(res => {
                this.loading = false;
                if (res.success) {
                    that.archiveData = res.result;
                }
            });
        },
        // 切换页号
        changePage(v) {
            this.itemSearchForm.pageNumber = v;
            this.getArchiveItemListFx();
        },
        // 切换页码
        changePageSize(v) {
            this.itemSearchForm.pageSize = v;
            this.getArchiveItemListFx();
        },
        // 文件预览
        showFile(v) {
            if (v.hasBan) {
                this.$Modal.confirm({
                    title: "该文件已被封存",
                    content: "该文件已被封存，确定还要预览吗?",
                    loading: true,
                    onOk: () => {
                        this.$Modal.remove();
                        window.open(v.ipAddress + "?preview=true");
                    }
                });
            } else {
                if (this.$route.meta.permTypes && this.$route.meta.permTypes.includes("audit")) {
                    window.open(v.ipAddress + "?preview=true");
                } else {
                    this.$Message.warning("您无权限预览");
                }
            }
        },
        showFile2(e) {
            window.open(e.ipAddress + "?preview=true");
            if (e.ipAddress2 != undefined && e.ipAddress2 != "") {
                window.open(e.ipAddress2 + "?preview=true");
            }
            if (e.ipAddress3 != undefined && e.ipAddress3 != "") {
                window.open(e.ipAddress3 + "?preview=true");
            }
        },
        rowClassNmae(row, index) {
            if (row.id == this.selectRow.id) {
                return "rowClassNmaeColor";
            }
            return "";
        },
        changeAddPayFormDate(e) {
            this.addPayForm.date = e;
        },
        changeAddPayFormCallTime(e) {
            this.addPayForm.callTime = e;
        },
        changeAddPayFormType(e) {
            if (e.length > 1) {
                this.addPayForm.typeItem = e[1];
                this.addPayForm.type = e[0];
            } else if (e.length > 0) {
                this.addPayForm.typeItem = "";
                this.addPayForm.type = e[0];
            } else {
                this.addPayForm.typeItem = "";
                this.addPayForm.type = "";
            }
        },
    },
    mounted() {
        // 计算高度
        this.minHeight = Number((window.innerHeight - 160) / 2) + "px";
        this.minHeight2 = Number((window.innerHeight - 300)) + "px";
        this.init();
    }
};
</script>

<style lang="less">
.search {
    height: 100%;

    .operation {
        margin-bottom: 2vh;
    }

    .select-count {
        font-weight: 600;
        color: #40a9ff;
    }

    .select-clear {
        margin-left: 10px;
    }

    .page {
        margin-top: 2vh;
    }

    .drop-down {
        margin-left: 5px;
    }
}

.filter-panel {
    width: 166px;
    min-height: 120px;
    height: 200px;
    position: absolute;
    background-color: white;
    z-index: 9999;
    margin-left: 1px;
    overflow-y: scroll;
    border: 1px solid blue;
    top: 35px;
    right: 10px;
}

.showFilterPanelFlag {
    position: static !important;
    right: 10px;
    margin-right: 10px;
}

.ivu-table td {
    height: 38px !important;
}

.ivu-table-cell-with-expand {
    height: 38px !important;
    line-height: 38px !important;
}

.ivu-table .rowClassNmaeColor td {
    background-color: #dfe1e3 !important;
    font-size: 14px;
}

@keyframes error404animation {
    0% {
        transform: rotateZ(0deg);
    }

    20% {
        transform: rotateZ(-60deg);
    }

    40% {
        transform: rotateZ(-10deg);
    }

    60% {
        transform: rotateZ(50deg);
    }

    80% {
        transform: rotateZ(-20deg);
    }

    100% {
        transform: rotateZ(0deg);
    }
}

.error404 {
    &-body-con {
        width: 700px;
        height: 200px;
        position: absolute;
        left: 50%;
        top: 50%;
        transform: translate(-50%, -50%);

        &-title {
            text-align: center;
            font-size: 100px;
            font-weight: 700;
            color: #2d8cf0;
            height: 160px;
            line-height: 160px;
            margin-top: 40px;

            span {
                display: inline-block;
                color: #19be6b;
                font-size: 130px;
                animation: error404animation 3s ease 0s infinite alternate;
            }
        }

        &-message {
            display: block;
            text-align: center;
            font-size: 30px;
            font-weight: 500;
            letter-spacing: 12px;
            color: #dddde2;
        }
    }

    &-btn-con {
        text-align: center;
        padding: 20px 0;
        margin-bottom: 40px;
    }
}

.buttonBox {
    display: flex;
    margin: 6px 0;
}

.smallButton {
    margin: 0 10px;
}

.demo-split {
    border: 1px solid #dcdee2;
    height: 100%;
}

.demo-split-pane {
    padding: 10px;
    height: 100%;
}

.jdsadhjqjkdads {
    max-height: 500px;
    overflow-y: scroll;
}

.ivu-table-tbody {
    overflow-x: scroll;
}
</style>
