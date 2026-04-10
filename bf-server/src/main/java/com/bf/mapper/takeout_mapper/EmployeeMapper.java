package com.bf.mapper.takeout_mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.github.pagehelper.Page;
import com.bf.annotation.AutoFill;
import com.bf.dto.EmployeePageQueryDTO;
import com.bf.entity.Employee;
import com.bf.enumeration.OperationType;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface EmployeeMapper extends BaseMapper<Employee> {

    /**
     * 根据用户名查询员工
     * @param username
     * @return
     */
    @Select("SELECT id, username, name, password, phone, sex, id_number, status, create_time, update_time, create_user, update_user FROM employee WHERE username = #{username}")
    Employee getByUsername(String username);

    /**
     * 插入员工数据
     * @param employee
     */
    @Insert("insert into employee (name, username, password, phone, sex, id_number, status, create_time, update_time, create_user, update_user)" +
            "values"+
            "(#{name}, #{username}, #{password}, #{phone}, #{sex}, #{idNumber}, #{status}, #{createTime}, #{updateTime}, #{createUser}, #{updateUser})"
    )
    @AutoFill(value = OperationType.INSERT)
    int insert(Employee employee);
    /**
     * 分页查询
     * @param employeePageQueryDTO
     * @return
     */
    Page<Employee> papageQuery(EmployeePageQueryDTO employeePageQueryDTO);

    /**
     * 更新员工信息
     * @param employee
     */
    void update(Employee employee);
    /**
     * 根据id查询员工
     * @param id
     * @return
     */
    @Select("SELECT id, username, name, password, phone, sex, id_number, status, create_time, update_time, create_user, update_user FROM employee WHERE id = #{id}")
    Employee getById(Long id);
}
