# 地震灾备演练与应急管理系统 - 完整接口文档

## 基础信息

| 项目     | 内容                           |
| :------- | :----------------------------- |
| 基础URL  | `http://localhost:8080/api/dr` |
| 请求方式 | RESTful                        |
| 数据格式 | JSON                           |
| 字符编码 | UTF-8                          |

## 统一返回格式

json

```
{
  "code": 200,
  "msg": "success",
  "data": {}
}
```



| 字段 | 类型         | 说明                     |
| :--- | :----------- | :----------------------- |
| code | Integer      | 状态码，200成功，500失败 |
| msg  | String       | 提示信息                 |
| data | Object/Array | 返回数据                 |

------

## 一、灾情场景管理接口

### 1.1 查询所有场景

**接口地址**: `GET http://localhost:8080/api/dr/scenarios`

**返回示例**:

json

```
{
  "code": 200,
  "msg": "success",
  "data": [
    {
      "scenarioId": 1,
      "scenarioName": "柳州5.2级地震+暴雨复合灾害",
      "earthquakeMagnitude": 5.2,
      "epicenterDistanceKm": 15,
      "aftershockCount": 5,
      "hasRainfall": true,
      "rainfallMm": 80,
      "powerOutageSimulated": true,
      "createdAt": "2026-05-20 10:00:00",
      "createdBy": "admin"
    },
    {
      "scenarioId": 2,
      "scenarioName": "强震6.0级+断电场景",
      "earthquakeMagnitude": 6.0,
      "epicenterDistanceKm": 10,
      "aftershockCount": 8,
      "hasRainfall": false,
      "rainfallMm": null,
      "powerOutageSimulated": true,
      "createdAt": "2026-05-20 10:30:00",
      "createdBy": "admin"
    }
  ]
}
```



### 1.2 根据ID查询场景

**接口地址**: `GET http://localhost:8080/api/dr/scenarios/{id}`

**路径参数**:

| 参数 | 类型    | 说明   |
| :--- | :------ | :----- |
| id   | Integer | 场景ID |

**返回示例**:

json

```
{
  "code": 200,
  "msg": "success",
  "data": {
    "scenarioId": 1,
    "scenarioName": "柳州5.2级地震+暴雨复合灾害",
    "earthquakeMagnitude": 5.2,
    "epicenterDistanceKm": 15,
    "aftershockCount": 5,
    "hasRainfall": true,
    "rainfallMm": 80,
    "powerOutageSimulated": true,
    "createdAt": "2026-05-20 10:00:00",
    "createdBy": "admin"
  }
}
```



### 1.3 新增场景

**接口地址**: `POST http://localhost:8080/api/dr/scenarios`

**请求体**:

json

```
{
  "scenarioName": "7.0级强震+海啸场景",
  "earthquakeMagnitude": 7.0,
  "epicenterDistanceKm": 25,
  "aftershockCount": 15,
  "hasRainfall": true,
  "rainfallMm": 120,
  "powerOutageSimulated": true,
  "createdBy": "admin"
}
```



**返回示例**:

json

```
{
  "code": 200,
  "msg": "success",
  "data": null
}
```



### 1.4 修改场景

**接口地址**: `PUT http://localhost:8080/api/dr/scenarios/{id}`

**路径参数**:

| 参数 | 类型    | 说明   |
| :--- | :------ | :----- |
| id   | Integer | 场景ID |

**请求体**:

json

```
{
  "scenarioName": "7.0级强震+海啸场景（修改）",
  "earthquakeMagnitude": 7.2,
  "epicenterDistanceKm": 20,
  "aftershockCount": 20,
  "hasRainfall": true,
  "rainfallMm": 150,
  "powerOutageSimulated": true,
  "createdBy": "admin"
}
```



**返回示例**:

json

```
{
  "code": 200,
  "msg": "success",
  "data": null
}
```



### 1.5 删除场景

**接口地址**: `DELETE http://localhost:8080/api/dr/scenarios/{id}`

**路径参数**:

| 参数 | 类型    | 说明   |
| :--- | :------ | :----- |
| id   | Integer | 场景ID |

**返回示例**:

json

```
{
  "code": 200,
  "msg": "success",
  "data": null
}
```



**错误返回（有关联演练）**:

json

```
{
  "code": 500,
  "msg": "该场景已被演练引用，无法删除",
  "data": null
}
```



------

## 二、灾备配置管理接口

### 2.1 查询所有配置

**接口地址**: `GET http://localhost:8080/api/dr/configs`

**返回示例**:

json

```
{
  "code": 200,
  "msg": "success",
  "data": [
    {
      "configId": 1,
      "clusterName": "核心交易系统",
      "primaryHost": "192.168.1.10",
      "primaryPort": 3306,
      "standbyHost": "192.168.1.20",
      "standbyPort": 3306,
      "replicationMode": "sync",
      "autoFailoverEnabled": true,
      "heartbeatIntervalSec": 5,
      "failoverThresholdSec": 30,
      "lastHealthCheck": "2026-05-21 08:00:00",
      "updatedAt": "2026-05-20 15:30:00"
    },
    {
      "configId": 2,
      "clusterName": "用户中心数据库",
      "primaryHost": "192.168.1.11",
      "primaryPort": 3306,
      "standbyHost": "192.168.1.21",
      "standbyPort": 3306,
      "replicationMode": "async",
      "autoFailoverEnabled": false,
      "heartbeatIntervalSec": 10,
      "failoverThresholdSec": 60,
      "lastHealthCheck": "2026-05-21 08:00:00",
      "updatedAt": "2026-05-20 14:00:00"
    }
  ]
}
```



### 2.2 根据ID查询配置

**接口地址**: `GET http://localhost:8080/api/dr/configs/{id}`

**路径参数**:

| 参数 | 类型    | 说明   |
| :--- | :------ | :----- |
| id   | Integer | 配置ID |

**返回示例**:

json

```
{
  "code": 200,
  "msg": "success",
  "data": {
    "configId": 1,
    "clusterName": "核心交易系统",
    "primaryHost": "192.168.1.10",
    "primaryPort": 3306,
    "standbyHost": "192.168.1.20",
    "standbyPort": 3306,
    "replicationMode": "sync",
    "autoFailoverEnabled": true,
    "heartbeatIntervalSec": 5,
    "failoverThresholdSec": 30,
    "lastHealthCheck": "2026-05-21 08:00:00",
    "updatedAt": "2026-05-20 15:30:00"
  }
}
```



### 2.3 新增配置

**接口地址**: `POST http://localhost:8080/api/dr/configs`

**请求体**:

json

```
{
  "clusterName": "订单数据库集群",
  "primaryHost": "192.168.1.13",
  "primaryPort": 3306,
  "standbyHost": "192.168.1.23",
  "standbyPort": 3306,
  "replicationMode": "sync",
  "autoFailoverEnabled": true,
  "heartbeatIntervalSec": 5,
  "failoverThresholdSec": 30
}
```



**返回示例**:

json

```
{
  "code": 200,
  "msg": "success",
  "data": null
}
```



### 2.4 修改配置

**接口地址**: `PUT http://localhost:8080/api/dr/configs/{id}`

**路径参数**:

| 参数 | 类型    | 说明   |
| :--- | :------ | :----- |
| id   | Integer | 配置ID |

**请求体**:

json

```
{
  "clusterName": "订单数据库集群（主备）",
  "primaryHost": "192.168.1.13",
  "primaryPort": 3306,
  "standbyHost": "192.168.1.23",
  "standbyPort": 3306,
  "replicationMode": "sync",
  "autoFailoverEnabled": true,
  "heartbeatIntervalSec": 3,
  "failoverThresholdSec": 20
}
```



**返回示例**:

json

```
{
  "code": 200,
  "msg": "success",
  "data": null
}
```



### 2.5 删除配置

**接口地址**: `DELETE http://localhost:8080/api/dr/configs/{id}`

**路径参数**:

| 参数 | 类型    | 说明   |
| :--- | :------ | :----- |
| id   | Integer | 配置ID |

**返回示例**:

json

```
{
  "code": 200,
  "msg": "success",
  "data": null
}
```



**错误返回（有关联演练）**:

json

```
{
  "code": 500,
  "msg": "该配置已被演练引用，无法删除",
  "data": null
}
```



------

## 三、演练核心接口

### 3.1 查询演练列表

**接口地址**: `GET http://localhost:8080/api/dr/drills`

**返回示例**:

json

```
{
  "code": 200,
  "msg": "success",
  "data": [
    {
      "drillId": 1,
      "scenarioId": 1,
      "scenarioName": "柳州5.2级地震+暴雨复合灾害",
      "configId": 1,
      "configName": "核心交易系统",
      "drillName": "2026年Q2地震灾备演练",
      "drillStartTime": "2026-05-20 10:00:00",
      "drillEndTime": "2026-05-20 10:08:30",
      "rtoTargetSec": 300,
      "rtoActualSec": 187,
      "rpoTargetMin": 5,
      "rpoActualMin": 2,
      "isAutoFailover": true,
      "switchoverDurationSec": 45,
      "dataLossBytes": 0,
      "drillScore": 92,
      "drillStatus": "success",
      "createdAt": "2026-05-20 09:55:00"
    },
    {
      "drillId": 2,
      "scenarioId": 2,
      "scenarioName": "强震6.0级+断电场景",
      "configId": 2,
      "configName": "用户中心数据库",
      "drillName": "2026年5月应急演练",
      "drillStartTime": "2026-05-19 14:00:00",
      "drillEndTime": "2026-05-19 14:15:00",
      "rtoTargetSec": 600,
      "rtoActualSec": 543,
      "rpoTargetMin": 10,
      "rpoActualMin": 8,
      "isAutoFailover": false,
      "switchoverDurationSec": 120,
      "dataLossBytes": 1024000,
      "drillScore": 78,
      "drillStatus": "success",
      "createdAt": "2026-05-19 13:50:00"
    }
  ]
}
```



### 3.2 查询演练详情（含任务列表）

**接口地址**: `GET http://localhost:8080/api/dr/drills/{id}`

**路径参数**:

| 参数 | 类型    | 说明   |
| :--- | :------ | :----- |
| id   | Integer | 演练ID |

**返回示例**:

json

```
{
  "code": 200,
  "msg": "success",
  "data": {
    "drillInfo": {
      "drillId": 1,
      "scenarioId": 1,
      "scenarioName": "柳州5.2级地震+暴雨复合灾害",
      "configId": 1,
      "configName": "核心交易系统",
      "drillName": "2026年Q2地震灾备演练",
      "drillStartTime": "2026-05-20 10:00:00",
      "drillEndTime": "2026-05-20 10:08:30",
      "rtoTargetSec": 300,
      "rtoActualSec": 187,
      "rpoTargetMin": 5,
      "rpoActualMin": 2,
      "isAutoFailover": true,
      "switchoverDurationSec": 45,
      "dataLossBytes": 0,
      "drillScore": 92,
      "drillStatus": "success"
    },
    "tasks": [
      {
        "taskId": 1,
        "taskType": "failover",
        "taskTypeName": "主备切换",
        "assignedTo": "张三",
        "assignedAt": "2026-05-20 10:00:00",
        "completedAt": "2026-05-20 10:00:45",
        "responseTimeSec": 45,
        "taskStatus": "completed",
        "taskResult": "切换成功，RTO=45秒"
      },
      {
        "taskId": 2,
        "taskType": "data_check",
        "taskTypeName": "数据检查",
        "assignedTo": "李四",
        "assignedAt": "2026-05-20 10:00:00",
        "completedAt": "2026-05-20 10:05:00",
        "responseTimeSec": 300,
        "taskStatus": "completed",
        "taskResult": "数据一致性校验通过"
      }
    ]
  }
}
```



### 3.3 开始演练

**接口地址**: `POST http://localhost:8080/api/dr/drills/start`

**请求体**:

json

```
{
  "scenarioId": 1,
  "configId": 1,
  "drillName": "2026年5月地震应急演练",
  "rtoTargetSec": 300,
  "rpoTargetMin": 5,
  "isAutoFailover": true,
  "assignee": "张三"
}
```



**返回示例**:

json

```
{
  "code": 200,
  "msg": "success",
  "data": {
    "drillId": 3,
    "drillName": "2026年5月地震应急演练",
    "drillStartTime": "2026-05-21 09:00:00",
    "drillStatus": "running",
    "rtoTargetSec": 300,
    "rpoTargetMin": 5,
    "tasks": [
      {
        "taskId": 5,
        "taskType": "failover",
        "assignedTo": "张三",
        "assignedAt": "2026-05-21 09:00:00",
        "taskStatus": "pending"
      }
    ]
  }
}
```



### 3.4 手动执行主备切换

**接口地址**: `POST http://localhost:8080/api/dr/drills/{id}/failover`

**路径参数**:

| 参数 | 类型    | 说明   |
| :--- | :------ | :----- |
| id   | Integer | 演练ID |

**返回示例**:

json

```
{
  "code": 200,
  "msg": "success",
  "data": {
    "drillId": 3,
    "switchoverStartTime": "2026-05-21 09:05:00",
    "switchoverEndTime": "2026-05-21 09:05:47",
    "switchoverDurationSec": 47,
    "dataLossBytes": 0,
    "newPrimaryHost": "192.168.1.20",
    "newPrimaryPort": 3306
  }
}
```



**错误返回**:

json

```
{
  "code": 500,
  "msg": "切换失败：主库无法连接",
  "data": null
}
```



### 3.5 结束演练

**接口地址**: `POST http://localhost:8080/api/dr/drills/{id}/complete`

**路径参数**:

| 参数 | 类型    | 说明   |
| :--- | :------ | :----- |
| id   | Integer | 演练ID |

**返回示例**:

json

```
{
  "code": 200,
  "msg": "success",
  "data": {
    "drillId": 3,
    "drillStatus": "success",
    "drillScore": 95,
    "grade": "A",
    "rtoActualSec": 187,
    "rpoActualMin": 2,
    "evaluation": "演练结果优秀，RTO/RPO均达标"
  }
}
```



------

## 四、监控指标接口

### 4.1 获取最新监控指标

**接口地址**: `GET http://localhost:8080/api/dr/metrics/latest?configId={configId}`

**请求参数**:

| 参数     | 类型    | 必填 | 说明   |
| :------- | :------ | :--- | :----- |
| configId | Integer | 是   | 配置ID |

**返回示例**:

json

```
{
  "code": 200,
  "msg": "success",
  "data": {
    "metricId": 100,
    "configId": 1,
    "clusterName": "核心交易系统",
    "collectionTime": "2026-05-21 09:00:00",
    "primaryLsn": "0/3B2A1E0",
    "standbyLsn": "0/3B2A1E0",
    "replicationLagBytes": 0,
    "replicationLagSec": 0.05,
    "isPrimaryAlive": true,
    "isStandbyAlive": true,
    "lastHeartbeat": "2026-05-21 09:00:00",
    "healthStatus": "healthy"
  }
}
```



### 4.2 获取历史监控指标（时序）

**接口地址**: `GET http://localhost:8080/api/dr/metrics/history`

**请求参数**:

| 参数      | 类型    | 必填 | 说明                           |
| :-------- | :------ | :--- | :----------------------------- |
| configId  | Integer | 是   | 配置ID                         |
| startTime | String  | 是   | 开始时间 (yyyy-MM-dd HH:mm:ss) |
| endTime   | String  | 是   | 结束时间 (yyyy-MM-dd HH:mm:ss) |

**返回示例**:

json

```
{
  "code": 200,
  "msg": "success",
  "data": {
    "configId": 1,
    "clusterName": "核心交易系统",
    "metrics": [
      {
        "collectionTime": "2026-05-21 08:00:00",
        "replicationLagSec": 0.03,
        "isPrimaryAlive": true
      },
      {
        "collectionTime": "2026-05-21 08:05:00",
        "replicationLagSec": 0.05,
        "isPrimaryAlive": true
      },
      {
        "collectionTime": "2026-05-21 08:10:00",
        "replicationLagSec": 0.04,
        "isPrimaryAlive": true
      }
    ]
  }
}
```



### 4.3 批量获取所有集群最新状态

**接口地址**: `GET http://localhost:8080/api/dr/metrics/all-clusters`

**返回示例**:

json

```
{
  "code": 200,
  "msg": "success",
  "data": [
    {
      "configId": 1,
      "clusterName": "核心交易系统",
      "replicationLagSec": 0.05,
      "isPrimaryAlive": true,
      "isStandbyAlive": true,
      "healthStatus": "healthy"
    },
    {
      "configId": 2,
      "clusterName": "用户中心数据库",
      "replicationLagSec": 1.2,
      "isPrimaryAlive": true,
      "isStandbyAlive": true,
      "healthStatus": "warning"
    },
    {
      "configId": 3,
      "clusterName": "订单数据库集群",
      "replicationLagSec": null,
      "isPrimaryAlive": false,
      "isStandbyAlive": true,
      "healthStatus": "critical"
    }
  ]
}
```



------

## 五、应急任务接口

### 5.1 获取演练的任务列表

**接口地址**: `GET http://localhost:8080/api/dr/tasks?drillId={drillId}`

**请求参数**:

| 参数    | 类型    | 必填 | 说明   |
| :------ | :------ | :--- | :----- |
| drillId | Integer | 是   | 演练ID |

**返回示例**:

json

```
{
  "code": 200,
  "msg": "success",
  "data": [
    {
      "taskId": 5,
      "drillId": 3,
      "taskType": "failover",
      "taskTypeName": "主备切换",
      "assignedTo": "张三",
      "assignedAt": "2026-05-21 09:00:00",
      "completedAt": null,
      "responseTimeSec": null,
      "taskStatus": "pending",
      "taskResult": null
    },
    {
      "taskId": 6,
      "drillId": 3,
      "taskType": "data_check",
      "taskTypeName": "数据检查",
      "assignedTo": "李四",
      "assignedAt": "2026-05-21 09:00:00",
      "completedAt": "2026-05-21 09:03:00",
      "responseTimeSec": 180,
      "taskStatus": "completed",
      "taskResult": "数据检查通过"
    }
  ]
}
```



### 5.2 完成任务

**接口地址**: `PUT http://localhost:8080/api/dr/tasks/{id}/complete`

**路径参数**:

| 参数 | 类型    | 说明   |
| :--- | :------ | :----- |
| id   | Integer | 任务ID |

**请求体**:

json

```
{
  "taskResult": "主备切换成功，数据一致性校验通过",
  "responseTimeSec": 45
}
```



**返回示例**:

json

```
{
  "code": 200,
  "msg": "success",
  "data": {
    "taskId": 5,
    "taskStatus": "completed",
    "completedAt": "2026-05-21 09:00:45",
    "responseTimeSec": 45
  }
}
```



------

## 六、备份管理接口

### 6.1 查询备份集列表

**接口地址**: `GET http://localhost:8080/api/dr/backups?configId={configId}`

**请求参数**:

| 参数     | 类型    | 必填 | 说明   |
| :------- | :------ | :--- | :----- |
| configId | Integer | 是   | 配置ID |

**返回示例**:

json

```
{
  "code": 200,
  "msg": "success",
  "data": [
    {
      "backupId": 1,
      "configId": 1,
      "clusterName": "核心交易系统",
      "backupType": "full",
      "backupTypeName": "全量备份",
      "backupTime": "2026-05-21 02:00:00",
      "backupSizeBytes": 1073741824,
      "backupSizeReadable": "1.00 GB",
      "backupPath": "/backup/full_20260521/",
      "isOffsite": true,
      "offsiteLocation": "南宁机房",
      "retentionDays": 30,
      "integrityCheckPassed": true
    },
    {
      "backupId": 2,
      "configId": 1,
      "clusterName": "核心交易系统",
      "backupType": "incremental",
      "backupTypeName": "增量备份",
      "backupTime": "2026-05-21 06:00:00",
      "backupSizeBytes": 52428800,
      "backupSizeReadable": "50.00 MB",
      "backupPath": "/backup/inc_20260521_06/",
      "isOffsite": true,
      "offsiteLocation": "南宁机房",
      "retentionDays": 7,
      "integrityCheckPassed": true
    }
  ]
}
```



### 6.2 新增备份记录

**接口地址**: `POST http://localhost:8080/api/dr/backups`

**请求体**:

json

```
{
  "configId": 1,
  "backupType": "full",
  "backupTime": "2026-05-21 14:00:00",
  "backupSizeBytes": 1073741824,
  "backupPath": "/backup/full_20260521_14/",
  "isOffsite": true,
  "offsiteLocation": "南宁机房",
  "retentionDays": 30
}
```



**返回示例**:

json

```
{
  "code": 200,
  "msg": "success",
  "data": {
    "backupId": 3,
    "integrityCheckPassed": false
  }
}
```



### 6.3 触发备份完整性校验

**接口地址**: `POST http://localhost:8080/api/dr/backups/{id}/check`

**路径参数**:

| 参数 | 类型    | 说明   |
| :--- | :------ | :----- |
| id   | Integer | 备份ID |

**返回示例**:

json

```
{
  "code": 200,
  "msg": "success",
  "data": {
    "backupId": 3,
    "integrityCheckPassed": true,
    "checkTime": "2026-05-21 14:05:00",
    "checkResult": "备份文件完整性校验通过，MD5一致"
  }
}
```



**校验失败示例**:

json

```
{
  "code": 200,
  "msg": "success",
  "data": {
    "backupId": 3,
    "integrityCheckPassed": false,
    "checkTime": "2026-05-21 14:05:00",
    "checkResult": "备份文件损坏，MD5不匹配，请重新备份"
  }
}
```



------

## 七、能力评分接口

### 7.1 查询某次演练的评分

**接口地址**: `GET http://localhost:8080/api/dr/scores?drillId={drillId}`

**请求参数**:

| 参数    | 类型    | 必填 | 说明   |
| :------ | :------ | :--- | :----- |
| drillId | Integer | 是   | 演练ID |

**返回示例**:

json

```
{
  "code": 200,
  "msg": "success",
  "data": {
    "scoreId": 1,
    "drillId": 1,
    "drillName": "2026年Q2地震灾备演练",
    "scoringDate": "2026-05-20",
    "rtoComplianceRate": 100.0,
    "rpoComplianceRate": 100.0,
    "drillFrequencyMonth": 2,
    "avgSwitchoverTimeSec": 45.0,
    "backupCoverageRate": 100.0,
    "offsiteBackupRatio": 80.0,
    "totalScore": 92,
    "grade": "A",
    "evaluation": "优秀：RTO/RPO均达标，演练流程规范"
  }
}
```



### 7.2 查询评分趋势

**接口地址**: `GET http://localhost:8080/api/dr/scores/trend?configId={configId}`

**请求参数**:

| 参数     | 类型    | 必填 | 说明   |
| :------- | :------ | :--- | :----- |
| configId | Integer | 是   | 配置ID |

**返回示例**:

json

```
{
  "code": 200,
  "msg": "success",
  "data": {
    "configId": 1,
    "clusterName": "核心交易系统",
    "trend": [
      {
        "drillId": 1,
        "drillName": "Q1灾备演练",
        "drillDate": "2026-01-15",
        "totalScore": 75,
        "grade": "C"
      },
      {
        "drillId": 2,
        "drillName": "Q2灾备演练",
        "drillDate": "2026-04-20",
        "totalScore": 85,
        "grade": "B"
      },
      {
        "drillId": 3,
        "drillName": "地震专项演练",
        "drillDate": "2026-05-20",
        "totalScore": 92,
        "grade": "A"
      }
    ]
  }
}
```



------

## 八、灾备大盘接口

### 8.1 获取灾备大盘数据

**接口地址**: `GET http://localhost:8080/api/dr/dashboard`

**返回示例**:

json

```
{
  "code": 200,
  "msg": "success",
  "data": {
    "summary": {
      "totalClusters": 3,
      "healthyClusters": 2,
      "warningClusters": 1,
      "criticalClusters": 0,
      "totalDrillsThisMonth": 2,
      "avgDrillScore": 85.5
    },
    "clusters": [
      {
        "configId": 1,
        "clusterName": "核心交易系统",
        "healthStatus": "healthy",
        "replicationLagSec": 0.05,
        "lastDrillScore": 92,
        "lastDrillDate": "2026-05-20"
      },
      {
        "configId": 2,
        "clusterName": "用户中心数据库",
        "healthStatus": "warning",
        "replicationLagSec": 1.2,
        "lastDrillScore": 78,
        "lastDrillDate": "2026-05-19"
      },
      {
        "configId": 3,
        "clusterName": "订单数据库集群",
        "healthStatus": "healthy",
        "replicationLagSec": 0.08,
        "lastDrillScore": null,
        "lastDrillDate": null
      }
    ],
    "rtoComplianceRate": 100.0,
    "rpoComplianceRate": 100.0,
    "backupCoverageRate": 100.0,
    "offsiteBackupRatio": 80.0,
    "recentDrills": [
      {
        "drillId": 3,
        "drillName": "地震专项演练",
        "drillDate": "2026-05-20",
        "drillScore": 92
      },
      {
        "drillId": 2,
        "drillName": "Q2灾备演练",
        "drillDate": "2026-04-20",
        "drillScore": 85
      }
    ]
  }
}
```



------

## 九、模拟故障注入接口（测试用）

### 9.1 模拟故障注入

**接口地址**: `POST http://localhost:8080/api/dr/simulate/fault`

**请求体**:

json

```
{
  "configId": 1,
  "faultType": "power_outage",
  "durationSec": 60,
  "clusterName": "核心交易系统"
}
```



**faultType 枚举值**:

| 值            | 说明                |
| :------------ | :------------------ |
| power_outage  | 模拟断电            |
| network_split | 模拟网络分区        |
| mysql_kill    | 模拟MySQL进程被杀死 |

**返回示例**:

json

```
{
  "code": 200,
  "msg": "success",
  "data": {
    "configId": 1,
    "clusterName": "核心交易系统",
    "faultType": "power_outage",
    "faultTypeName": "模拟断电",
    "startTime": "2026-05-21 09:30:00",
    "endTime": "2026-05-21 09:31:00",
    "durationSec": 60,
    "status": "completed",
    "message": "故障注入完成，已自动恢复"
  }
}
```



------

## 十、WebSocket 消息推送

### 10.1 连接信息

**连接地址**: `ws://localhost:8080/ws/tasks`

### 10.2 消息格式

**新任务推送**:

json

```
{
  "type": "new_task",
  "drillId": 3,
  "taskId": 5,
  "taskType": "failover",
  "taskTypeName": "主备切换",
  "assignedTo": "张三",
  "assignedAt": "2026-05-21 09:00:00"
}
```



**演练状态变更**:

json

```
{
  "type": "drill_status_change",
  "drillId": 3,
  "oldStatus": "running",
  "newStatus": "success",
  "timestamp": "2026-05-21 09:08:30"
}
```



**告警推送**:

json

```
{
  "type": "alert",
  "level": "warning",
  "configId": 2,
  "clusterName": "用户中心数据库",
  "message": "复制延迟超过阈值，当前延迟1.2秒",
  "timestamp": "2026-05-21 09:05:00"
}
```



------

## 错误码说明

| 错误码 | 说明           |
| :----- | :------------- |
| 200    | 成功           |
| 400    | 请求参数错误   |
| 401    | 未授权         |
| 403    | 禁止访问       |
| 404    | 资源不存在     |
| 500    | 服务器内部错误 |

**错误返回示例**:

json

```
{
  "code": 400,
  "msg": "参数校验失败：scenarioId不能为空",
  "data": null
}
```