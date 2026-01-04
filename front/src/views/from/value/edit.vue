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
            <FormItem label="字段名" prop="title">
                <Input v-model="form.title" readonly style="width:570px" />
            </FormItem>
            <FormItem label="字段备注" prop="remark">
                <Input v-model="form.remark" readonly style="width:570px" />
            </FormItem>
            <FormItem label="字段值" prop="value">
                <Input v-model="form.value" readonly style="width:570px" />
            </FormItem>
            <FormItem label="实体文件ID" prop="itemId">
                <Input v-model="form.itemId" readonly style="width:570px" />
            </FormItem>
            <FormItem label="字段ID" prop="fieldId">
                <Input v-model="form.fieldId" readonly style="width:570px" />
            </FormItem>
            <FormItem label="排序值" prop="sortOrder">
                <InputNumber v-model="form.sortOrder" min="0" max="5000000" readonly style="width:570px"></InputNumber>
            </FormItem>
            <FormItem label="特殊类型" prop="specialType">
                <Input v-model="form.specialType" readonly style="width:570px" />
            </FormItem>
            <FormItem label="特殊备注" prop="specialRemark">
                <Input v-model="form.specialRemark" readonly style="width:570px" />
            </FormItem>
            <FormItem label="选项列表" prop="specialList">
                <Input v-model="form.specialList" readonly style="width:570px" />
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
    editArCommonArchiveValue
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
                remark: "",
                value: "",
                itemId: "",
                fieldId: "",
                sortOrder: 0,
                specialType: "",
                specialRemark: "",
                specialList: "",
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
                    editArCommonArchiveValue(this.form).then(res => {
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
