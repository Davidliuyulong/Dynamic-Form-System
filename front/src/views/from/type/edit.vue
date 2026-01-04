<template>
<div>
    <Card>
        <div slot="title">
            <div class="edit-head">
                <a @click="close" class="back-title">
                    <Icon type="ios-arrow-back" />返回
                </a>
                <div class="head-name">详情</div>
                <span></span>
                <a @click="close" class="window-close">
                    <Icon type="ios-close" size="31" class="ivu-icon-ios-close" />
                </a>
            </div>
        </div>
        <Form ref="form" :model="form" :label-width="100" :rules="formValidate" label-position="left">
            <FormItem label="档案类型名称" prop="title">
                <Input v-model="form.title" readonly style="width:570px" />
            </FormItem>
            <FormItem label="父id" prop="parentId">
                <Input v-model="form.parentId" readonly style="width:570px" />
            </FormItem>
            <FormItem label="是否为父节点" prop="isParent">
                <Input v-model="form.isParent" readonly style="width:570px" />
            </FormItem>
            <FormItem label="排序值" prop="sortOrder">
                <InputNumber v-model="form.sortOrder" min="0" max="5000000" readonly style="width:570px"></InputNumber>
            </FormItem>
            <FormItem label="是否启用" prop="status">
                <Input v-model="form.status" readonly style="width:570px" />
            </FormItem>
            <FormItem label="父节点名称" prop="parentTitle">
                <Input v-model="form.parentTitle" readonly style="width:570px" />
            </FormItem>
            <FormItem label="是否选择" prop="selected">
                <Input v-model="form.selected" readonly style="width:570px" />
            </FormItem>
            <FormItem label="子部门" prop="children">
                <Input v-model="form.children" readonly style="width:570px" />
            </FormItem>
            <FormItem label="扩展" prop="expand">
                <Input v-model="form.expand" readonly style="width:570px" />
            </FormItem>
            <FormItem label="档案编号前缀" prop="numberHeader">
                <Input v-model="form.numberHeader" readonly style="width:570px" />
            </FormItem>
            <FormItem label="入库员工" prop="filerName">
                <Input v-model="form.filerName" readonly style="width:570px" />
            </FormItem>
            <FormItem label="入库员工工号" prop="filerNumber">
                <Input v-model="form.filerNumber" readonly style="width:570px" />
            </FormItem>
            <FormItem label="入库时间" prop="filerTime">
                <Input v-model="form.filerTime" readonly style="width:570px" />
            </FormItem>
            <FormItem label="档案受控等级" prop="conLevel">
                <Input v-model="form.conLevel" readonly style="width:570px" />
            </FormItem>
            <FormItem label="档案保存时间" prop="saveTime">
                <Input v-model="form.saveTime" readonly style="width:570px" />
            </FormItem>
            <FormItem label="封存状态" prop="hasBan">
                <Input v-model="form.hasBan" readonly style="width:570px" />
            </FormItem>
            <Form-item class="br">
                <!-- <Button @click="handleSubmit" :loading="submitLoading" type="primary">提交并保存</Button>
                <Button @click="handleReset">重置</Button> -->
                <Button type="dashed" @click="close">关闭</Button>
            </Form-item>
        </Form>
    </Card>
</div>
</template>

<script>
import {
    editArCommonArchiveMore
} from "./api.js";
export default {
    name: "edit",
    components: {},
    props: {
        data: Object
    },
    data() {
        return {
            submitLoading: false, // 表单提交状态
            form: { // 添加或编辑表单对象初始化数据
                title: "",
                parentId: "",
                isParent: "",
                sortOrder: 0,
                status: "",
                parentTitle: "",
                selected: "",
                children: "",
                expand: "",
                numberHeader: "",
                filerName: "",
                filerNumber: "",
                filerTime: "",
                conLevel: "",
                saveTime: "",
                hasBan: "",
            },
            // 表单验证规则
            formValidate: {}
        };
    },
    methods: {
        init() {
            this.handleReset();
            this.form = this.data;
        },
        handleReset() {
            this.$refs.form.resetFields();
        },
        handleSubmit() {
            this.$refs.form.validate(valid => {
                if (valid) {
                    editArCommonArchiveMore(this.form).then(res => {
                        this.submitLoading = false;
                        if (res.success) {
                            this.$Message.success("操作成功");
                            this.submited();
                        }
                    });
                }
            });
        },
        close() {
            this.$emit("close", true);
        },
        submited() {
            this.$emit("submited", true);
        }
    },
    mounted() {
        this.init();
    }
};
</script>

<style lang="less">
// 建议引入通用样式 具体路径自行修改 可删除下面样式代码
// @import "../../../styles/single-common.less";
.edit-head {
    display: flex;
    align-items: center;
    justify-content: space-between;
    position: relative;

    .back-title {
        color: #515a6e;
        display: flex;
        align-items: center;
    }

    .head-name {
        display: inline-block;
        height: 20px;
        line-height: 20px;
        font-size: 16px;
        color: #17233d;
        font-weight: 500;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
    }

    .window-close {
        z-index: 1;
        font-size: 12px;
        position: absolute;
        right: 0px;
        top: -5px;
        overflow: hidden;
        cursor: pointer;

        .ivu-icon-ios-close {
            color: #999;
            transition: color .2s ease;
        }
    }

    .window-close .ivu-icon-ios-close:hover {
        color: #444;
    }
}
</style>
