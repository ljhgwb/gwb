package com.itheima.jiankang.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itheima.jiankang.entity.HealthTip;
import com.itheima.jiankang.entity.User;
import com.itheima.jiankang.mapper.HealthTipMapper;
import com.itheima.jiankang.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 应用启动初始化：自动创建管理员账号和健康小贴士数据
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final UserMapper userMapper;
    private final HealthTipMapper healthTipMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        initAdminUser();
        initHealthTips();
    }

    /** 初始化管理员账号: admin / admin123 */
    private void initAdminUser() {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, "admin");
        if (userMapper.selectCount(wrapper) == 0) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setNickname("系统管理员");
            admin.setHeight(java.math.BigDecimal.valueOf(175));
            admin.setGender(1);
            admin.setRole("ADMIN");
            userMapper.insert(admin);
            log.info("✅ 管理员账号已创建: admin / admin123");
        }
    }

    /** 初始化健康小贴士（如果表为空） */
    private void initHealthTips() {
        if (healthTipMapper.selectCount(null) > 0) return;

        String[][] tips = {
            {"每天至少喝8杯水(约2000ml)，保持身体水分平衡。", "general"},
            {"坚持每天30分钟中等强度运动，如快走、慢跑或游泳。", "exercise"},
            {"多吃新鲜蔬菜水果，保证每日维生素和纤维素摄入。", "diet"},
            {"成年人每晚应保证7-9小时的优质睡眠。", "sleep"},
            {"保持积极乐观的心态，适当地进行冥想或深呼吸练习。", "mental"},
            {"饭后散步15分钟有助于消化和控制血糖。", "general"},
            {"每周至少进行150分钟的中等强度有氧运动。", "exercise"},
            {"减少加工食品和高糖饮料的摄入。", "diet"},
            {"睡前1小时避免使用电子设备，有助于提高睡眠质量。", "sleep"},
            {"定期记录体重和身体数据，关注健康变化趋势。", "general"},
            {"运动前要充分热身，运动后要做拉伸放松。", "exercise"},
            {"早餐是一天中最重要的一餐，不要忽视。", "diet"},
            {"保持规律的作息时间，即使是周末也要尽量一致。", "sleep"},
            {"与朋友和家人保持良好的社交关系，有利于心理健康。", "mental"},
            {"每天步行10000步有助于心血管健康。", "exercise"},
            {"控制盐分摄入，每日不超过6克。", "diet"},
            {"避免在睡前大量进食，以免影响睡眠质量。", "sleep"},
            {"学会压力管理，找到适合自己的减压方式。", "mental"},
            {"定期体检，早发现早预防。", "general"},
            {"工作45分钟后休息5分钟，眺望远方保护视力。", "general"},
        };

        for (String[] tip : tips) {
            HealthTip ht = new HealthTip();
            ht.setContent(tip[0]);
            ht.setCategory(tip[1]);
            healthTipMapper.insert(ht);
        }
        log.info("✅ 健康小贴士数据已初始化 ({} 条)", tips.length);
    }
}
