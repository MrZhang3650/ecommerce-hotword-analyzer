<template>
    <div class="list-container">
        <el-form :inline="true">
            <el-form-item label="用户名：">
                <el-input v-model="queryForm.username" placeholder="用户名" />
            </el-form-item>
            <el-form-item label="角色">
                <el-input v-model="queryForm.role" placeholder="角色" />
            </el-form-item>

            <el-form-item>
                <el-button @click="onSearch()" type="primary">
                    <el-icon>
                        <Search />
                    </el-icon>查询</el-button>
                <el-button type="primary" @click="addUser()">
                    <el-icon>
                        <CirclePlus />
                    </el-icon>
                    新增</el-button>
                <!-- <el-button type="primary">
                    <el-icon>
                        <Edit />
                    </el-icon>
                    编辑</el-button> -->
                <el-button type="danger" @click="batchDelete()">
                    <el-icon>
                        <Delete />
                    </el-icon>批量删除</el-button>
            </el-form-item>
            <el-divider border-style="dashed" />
            <el-table border :data="dataUserList" v-loading="UserListLoading" style="width: 100%"
                :header-cell-style="{ background: '#f5f7fa' }" @selection-change="handleSelectionChange">
                <el-table-column type="selection" width="55" />
                <el-table-column header-align="center" align="center" prop="username" label="用户名" />
                <!-- <el-table-column header-align="center" align="center" prop="password" label="密码" /> -->
                <el-table-column header-align="center" align="center" prop="role" label="角色" />
                <el-table-column header-align="center" align="center" prop="email" label="邮箱" />
                <el-table-column header-align="center" align="center" prop="createTime" label="创建时间" />
                <el-table-column header-align="center" align="center" prop="updateTime" label="更新时间" />
                <el-table-column header-align="center" align="center" label="操作" width="150">
                    <template #default="scope">
                        <el-button type="primary" size="small" style="width: 30%;"
                            @click="updateUser(scope.row)">编辑</el-button>
                        <el-button type="danger" size="small" @click="confirmDel(scope.row.id)" style="width: 30%;">删除</el-button>
                    </template>
                </el-table-column>
            </el-table>
        </el-form>
        <el-pagination @current-change="handleCurrentPageChange" background layout="prev, pager, next" :total="total"
            style="display: flex; justify-content: center;margin-top:15px " />
    </div>
    <AddOrUpadte @refresh="getList" ref="operateRef"></AddOrUpadte>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { adminAPI } from '@/api/admin-api';
import { onMounted } from 'vue';
import constants from '@/utils/constants';
import AddOrUpadte from './AddOrUpadte.vue';
import { ElMessage,ElMessageBox } from 'element-plus'
//列表数据
const dataUserList = ref([]);
//列表加载状态
const UserListLoading = ref(false);
//数据总条数
const total = ref(0);
//定义引用新增或修改组件的响应式变量
const operateRef = ref();
//所有选中的记录
const multipeSelection = ref([]);

//表单初始值
const queryFormState = {
    username: '',
    role: '',
    pageNum: 1,
    pageSize: constants.PAGE_SIZE
};

//表单查询条件对象
const queryForm = reactive({ ...queryFormState });

async function getList() {
    try {
        UserListLoading.value = true;
        let responseModel = await adminAPI.queryUserPageList(queryForm, queryForm.pageNum, queryForm.pageSize);
        // request.ts 响应拦截器已返回 response.data
        dataUserList.value = responseModel.data.list;
        total.value = responseModel.data.total;
    } catch (error) {
        console.error('获取用户列表失败:', error);
    } finally {
        UserListLoading.value = false;
    }
}

//查询方法
function onSearch() {
    queryForm.pageNum = 1;
    getList();
}

//翻页方法
function handleCurrentPageChange(val: number) {
    queryForm.pageNum = val;
    getList();
}

//获取删除行的用户ID方法
function confirmDel(id: number) {
    ElMessageBox.confirm('确定删除该用户吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
    }).then(() => {
        deleteUser(id);
    }).catch(() => {
        ElMessage({
            type: 'info',
            message: '已取消删除'
        });
    });
}

/**
 * 新增用户窗口
 */
function addUser() {
    operateRef.value.showModel()
}

/**
 * 修改用户窗口
 */
function updateUser(row: any) {
    operateRef.value.showModel(row)
}

/**
 * 删除用户信息
 */
async function deleteUser(id: number) {
    try {
        UserListLoading.value = true;
        console.log('删除用户id:', id);
        let ids = [id];
        await adminAPI.deleteUserInfo(ids);
        ElMessage.success('删除用户成功');
        getList();
    } catch (error) {
        console.error('删除用户失败:', error);
    } finally {
        UserListLoading.value = false;
    }
}

//选中记录
function handleSelectionChange(val: any) {
    multipeSelection.value = val;
}

//批量删除
async function batchDelete() {
    if (multipeSelection.value.length === 0) {
        ElMessage.warning('请选择要删除的用户');
        return;
    }
    try {
        UserListLoading.value = true;
        //获取选中记录的id
        let ids = multipeSelection.value.map((item: any) => item.id);
        await adminAPI.deleteUserInfo(ids);
        ElMessage.success('批量删除用户成功');
        getList();
    } catch (error) {
        console.error('批量删除用户失败:', error);
    } finally {
        UserListLoading.value = false;
    }
}

onMounted(() => {
    getList();
});
</script>