package com.bf.service.takeout_service;

import com.bf.dto.EmployeeDTO;
import com.bf.dto.EmployeeLoginDTO;
import com.bf.dto.EmployeePageQueryDTO;
import com.bf.dto.PasswordEditDTO;
import com.bf.entity.Employee;
import com.bf.result.PageResult;

public interface EmployeeService {

    /**
     * 员工登录
     * @param employeeLoginDTO
     * @return
     */
    Employee login(EmployeeLoginDTO employeeLoginDTO);

    /**
     * 新增员工
     * @param employeeDTO
     */
    void save(EmployeeDTO employeeDTO);

    /**
     * 分页查询
     * @param page
     * @return
     */
    PageResult pageQuery(EmployeePageQueryDTO page);

    /**
     * 启用禁用员工账号
     * @param status
     * @param id
     */
    void startorstop(Integer status, Long id);

    /**
     * 根据id查询员工
     * @param id
     * @return
     */
    Employee getById(Long id);

    /**
     * 编辑员工信息
     * @param employeeDTO
     */
    void update(EmployeeDTO employeeDTO);

    /**
     * 修改密码
     * @param passwordEditDTO
     */
    void updatePassword(PasswordEditDTO passwordEditDTO);
}
