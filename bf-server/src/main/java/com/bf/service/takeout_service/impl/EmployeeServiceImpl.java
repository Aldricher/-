package com.bf.service.takeout_service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.bf.constant.MessageConstant;
import com.bf.constant.PasswordConstant;
import com.bf.constant.StatusConstant;
import com.bf.context.BaseContext;
import com.bf.dto.EmployeeDTO;
import com.bf.dto.EmployeeLoginDTO;
import com.bf.dto.EmployeePageQueryDTO;
import com.bf.dto.PasswordEditDTO;
import com.bf.entity.Employee;
import com.bf.exception.AccountLockedException;
import com.bf.exception.AccountNotFoundException;
import com.bf.exception.PasswordErrorException;
import com.bf.mapper.takeout_mapper.EmployeeMapper;
import com.bf.result.PageResult;
import com.bf.service.takeout_service.EmployeeService;
import org.springframework.beans.BeanUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EmployeeServiceImpl extends ServiceImpl<EmployeeMapper, Employee> implements EmployeeService {

    @Resource
    private EmployeeMapper employeeMapper;

    /**
     * 员工登录
     *
     * @param employeeLoginDTO
     * @return
     */
    public Employee login(EmployeeLoginDTO employeeLoginDTO) {
        String username = employeeLoginDTO.getUsername();
        String password = employeeLoginDTO.getPassword();

        //1、根据用户名查询数据库中的数据
        Employee employee = employeeMapper.getByUsername(username);

        //2、处理各种异常情况（用户名不存在、密码不对、账号被锁定）
        if (employee == null) {
            //账号不存在
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }
        password = DigestUtils.md5DigestAsHex(password.getBytes());
        //密码比对
        // 进行MD5加密然后开始对比数据库的加密密码
        if (!password.equals(employee.getPassword())) {
            //密码错误
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
        }

        if (employee.getStatus() == StatusConstant.DISABLE) {
            //账号被锁定
            throw new AccountLockedException(MessageConstant.ACCOUNT_LOCKED);
        }

        //3、返回实体对象
        return employee;
    }
    /*
    * 新增员工
     */
    @Override
    public void save(EmployeeDTO employeeDTO) {
        Employee employee = new Employee();
        // 对象属性拷贝
        BeanUtils.copyProperties(employeeDTO, employee);
        // 设置默认密码 密码加密 md5
        employee.setPassword(DigestUtils.md5DigestAsHex(PasswordConstant.DEFAULT_PASSWORD.getBytes()));
        // 设置账号状态
        employee.setStatus(StatusConstant.ENABLE);
        // 设置创建时间
        employee.setCreateTime(LocalDateTime.now());
        employee.setUpdateTime(LocalDateTime.now());
        // 设置创建人
        employee.setCreateUser(BaseContext.getCurrentId());
        employee.setUpdateUser(BaseContext.getCurrentId());
        employeeMapper.insert(employee);
    }

    /*
    * 员工分页查询
     */
    @Override
    public PageResult pageQuery(EmployeePageQueryDTO employeePageQueryDTO) {
        PageHelper.startPage(employeePageQueryDTO.getPage(), employeePageQueryDTO.getPageSize());
        Page<Employee> page = employeeMapper.papageQuery(employeePageQueryDTO);
        long total = page.getTotal();
        List<Employee> records = page.getResult();
        return new PageResult(total, records);
    }
    /**
     * 启用禁用员工账号
     */

    @Override
    public void startorstop(Integer status, Long id) {
        // 使用 MP 的 update 方法
        Employee employee = Employee.builder()
                .status(status)
                .id(id)
                .build();
        //进行员工状态更新
        employeeMapper.updateById(employee); // 使用 MP 的 updateById

    }
    /**
     * 根据 id 查询员工信息
     */
    @Override
    public Employee getById(Long id) {
        // 使用 MP 的 selectById 方法
        Employee employee = employeeMapper.selectById(id);
        // 不显示密码
        employee.setPassword("******");
        return employee;
    }
    /**
     * 编辑员工信息
     */
    @Override
    public void update(EmployeeDTO employeeDTO) {
        Employee employee = new Employee();
        // 对象属性拷贝 因为之前有update方法 所以 直接调用就行 但是 实体类不一样所以需要转换一下
        BeanUtils.copyProperties(employeeDTO, employee);
        employee.setUpdateTime(LocalDateTime.now());
        employee.setUpdateUser(BaseContext.getCurrentId());
        employeeMapper.update(employee);
    }

    /**
     * 修改密码
     */
    @Override
    public void updatePassword(PasswordEditDTO passwordEditDTO) {
        //查询旧密码 看看旧密码对不对
        Employee employee = employeeMapper.getById(BaseContext.getCurrentId());
        String oldPassword = DigestUtils.md5DigestAsHex(passwordEditDTO.getOldPassword().getBytes());
        String newPassword = DigestUtils.md5DigestAsHex(passwordEditDTO.getNewPassword().getBytes());
        if (!oldPassword.equals(employee.getPassword())) {
            //旧密码错误
            throw new PasswordErrorException(MessageConstant.PASSWORD_EDIT_FAILED);
        }
        if(oldPassword.equals(newPassword))
        {
            //新密码不能与旧密码相同
            throw new PasswordErrorException(MessageConstant.PASSWORD_EQUAL);
        }
        employee.setPassword(newPassword);
        employeeMapper.update(employee);
    }
}
