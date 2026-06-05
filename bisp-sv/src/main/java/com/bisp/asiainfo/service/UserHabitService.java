package com.bisp.asiainfo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bisp.asiainfo.entity.UserHabit;

public interface UserHabitService extends IService<UserHabit>{

    public void updateUserHabits();
}
