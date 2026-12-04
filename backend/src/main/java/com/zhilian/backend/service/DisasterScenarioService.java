package com.zhilian.backend.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhilian.backend.entity.DisasterScenario;
import com.zhilian.backend.mapper.DisasterScenarioMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
     * @Author: zgj
     * @Date: 2026/12/3 10:00
     * @Description: 灾难场景服务类，负责灾难场景的CRUD操作
     **/
@Service
public class DisasterScenarioService extends ServiceImpl<DisasterScenarioMapper, DisasterScenario> {

    /**
     * @Author: zgj
     * @Date: 2026/12/3 10:15
     * @Param: 无
     * @Return: List<DisasterScenario> - 所有灾难场景列表
     * @Description: 获取所有灾难场景
     **/
    public List<DisasterScenario> getAllScenarios() {
        return list();
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/3 10:30
     * @Param: id - 场景ID
     * @Return: DisasterScenario - 场景实体
     * @Description: 根据ID获取灾难场景
     **/
    public DisasterScenario getScenarioById(Integer id) {
        return getById(id);
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/3 10:45
     * @Param: scenario - 场景实体
     * @Return: boolean - 创建是否成功
     * @Description: 创建灾难场景
     **/
    public boolean createScenario(DisasterScenario scenario) {
        scenario.setCreatedAt(LocalDateTime.now());
        return save(scenario);
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/3 11:00
     * @Param: scenario - 场景实体
     * @Return: boolean - 更新是否成功
     * @Description: 更新灾难场景
     **/
    public boolean updateScenario(DisasterScenario scenario) {
        return updateById(scenario);
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/3 11:15
     * @Param: id - 场景ID
     * @Return: boolean - 删除是否成功
     * @Description: 删除灾难场景
     **/
    public boolean deleteScenario(Integer id) {
        return removeById(id);
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/3 11:30
     * @Param: id - 场景ID
     * @Return: boolean - 是否被使用
     * @Description: 检查场景是否被演练使用
     **/
    public boolean isScenarioUsed(Integer id) {
        return count(new LambdaQueryWrapper<DisasterScenario>().eq(DisasterScenario::getScenarioId, id)) > 0;
    }
}
