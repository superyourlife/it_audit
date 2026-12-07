'use strict';

var KJDP = {};
var lan = ACTIVITI.language;
/*表单标识key*/
KJDP.formkeydefinition = {
  title: lan === 'zh' ? '选择表单' : 'Select Form',
  rowKey: 'formId', // id索引
  rowName: 'formName', // table弹窗选择后，表单显示rowName对应的值而不是rowKey对应的值
  url: '/form/publishedFormList', // 请求列表数据url
  method: 'POST', // 请求方法
  // type: "checkbox",// 多选/单选，checkbox or radio
  searchColumn: ['formName', 'formKey'], // 搜索字段
  columns: [
    {
      title: lan === 'zh' ? '表单名称' : 'Form Name',
      dataIndex: 'formName',
    },
    {
      title: lan === 'zh' ? '表单标识' : 'Form Key',
      dataIndex: 'formKey',
    },
    {
      title: lan === 'zh' ? '表单类型' : 'Form Type',
      dataIndex: 'formType',
      render: function(text) {
        if (text === 1)
          return lan === 'zh'
            ? '<span class="label label-info">URL表单</span>'
            : '<span class="label label-info">URL Form</span>';
        else if (text === 0)
          return lan === 'zh'
            ? '<span class="label label-success">系统表单</span>'
            : '<span class="label label-success">System Form</span>';
        else return text;
      },
    },
    {
      title: lan === 'zh' ? '版本' : 'Version',
      dataIndex: 'version',
    },
    {
      title: lan === 'zh' ? '发布时间' : 'Deployed Time',
      dataIndex: 'deployedTime',
      render: function(text) {
        if (text) return '<span class="glyphicon glyphicon-time table-clock"></span> ' + text;
        return text;
      },
    },
  ],
};

/*用户单选*/
KJDP.assignee = {
  title: lan === 'zh' ? '选择用户' : 'Select User',
  rowKey: 'userId', // id索引
  rowName: 'userName', // table弹窗选择后，表单显示rowName对应的值而不是rowKey对应的值
  url: '/user/userList', // 请求列表数据url
  method: 'GET', // 请求方法
  // type: "checkbox",// 多选/单选，checkbox or radio
  searchColumn: ['userId', 'userName'], // 搜索字段
  columns: [
    {
      title: lan === 'zh' ? '姓名' : 'User Name',
      dataIndex: 'userName',
    },
    {
      title: lan === 'zh' ? '员工编号' : 'User ID',
      dataIndex: 'userId',
    },
  ],
  save: function($scope) {
    if (!$scope.tableListDataCopy) {
      $scope.close();
      return;
    }

    // 选中的行
    var selectedRow = $scope.tableListDataCopy.filter(function(item) {
      if ($scope.type === 'radio') return $scope.selectedRowKeys === item[$scope.rowKey];
      return (
        $scope.selectedRowKeys.findIndex(function(childItem) {
          return item[$scope.rowKey] === childItem;
        }) !== -1
      );
    });

    // 选中行对应的名称
    var selectedRowNames = selectedRow
      .map(function(item) {
        return item[$scope.rowName];
      })
      .join(',');

    // 使用事件传递
    $scope.$emit('tableEvent', selectedRowNames, $scope.selectedRowKeys);

    $scope.close();
  },
};

/*用户多选*/
KJDP.candidateUser = Object.assign({}, KJDP.assignee, { type: 'checkbox' });

/*角色多选*/
KJDP.candidateGroup = {
  title: lan === 'zh' ? '选择角色' : 'Select Role',
  rowKey: 'roleId', // id索引
  rowName: 'roleName', // table弹窗选择后，表单显示rowName对应的值而不是rowKey对应的值
  url: '/user/roleList', // 请求列表数据url
  method: 'GET', // 请求方法
  type: 'checkbox', // 多选/单选，checkbox or radio
  searchColumn: ['roleId', 'roleName'], // 搜索字段
  columns: [
    {
      title: lan === 'zh' ? '角色名称' : 'Role Name',
      dataIndex: 'roleName',
    },
    {
      title: lan === 'zh' ? '角色编号' : 'Role ID',
      dataIndex: 'roleId',
    },
  ],
  save: KJDP.assignee.save,
};
