package com.zhilian.backend.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhilian.backend.entity.DrConfiguration;
import com.zhilian.backend.mapper.DrConfigurationMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
     * @Author: zgj
     * @Date: 2026/12/3 11:45
     * @Description: 集群配置服务类，负责DR集群配置的CRUD操作
     **/
@Service
public class DrConfigurationService extends ServiceImpl<DrConfigurationMapper, DrConfiguration> {

    /**
     * @Author: zgj
     * @Date: 2026/12/3 12:00
     * @Param: 无
     * @Return: List<DrConfiguration> - 所有集群配置列表
     * @Description: 获取所有DR集群配置
     **/
    public List<DrConfiguration> getAllConfigs() {
        return list();
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/3 12:15
     * @Param: id - 配置ID
     * @Return: DrConfiguration - 配置实体
     * @Description: 根据ID获取集群配置
     **/
    public DrConfiguration getConfigById(Integer id) {
        return getById(id);
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/3 12:30
     * @Param: config - 配置实体
     * @Return: boolean - 创建是否成功
     * @Description: 创建集群配置
     **/
    public boolean createConfig(DrConfiguration config) {
        config.setUpdatedAt(LocalDateTime.now());
        return save(config);
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/3 12:45
     * @Param: config - 配置实体
     * @Return: boolean - 更新是否成功
     * @Description: 更新集群配置
     **/
    public boolean updateConfig(DrConfiguration config) {
        config.setUpdatedAt(LocalDateTime.now());
        return updateById(config);
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/3 13:00
     * @Param: id - 配置ID
     * @Return: boolean - 删除是否成功
     * @Description: 删除集群配置
     **/
    public boolean deleteConfig(Integer id) {
        return removeById(id);
    }
}
