package com.timenw.coffeetracker.data.model

/**
 * 咖啡大类枚举 — 按制作方式分类
 * 每种咖啡包含：名称、图标、类别、咖啡因含量范围、标准杯容量
 */
enum class CoffeeType(
    val displayName: String,
    val emoji: String,
    val category: CoffeeCategory,
    val caffeineMin: Int,    // 最低咖啡因 mg
    val caffeineMax: Int,    // 最高咖啡因 mg
    val caffeineDefault: Int,// 默认咖啡因 mg
    val standardMl: Int      // 标准杯容量 ml
) {
    // ===== 意式浓缩系列 =====
    ESPRESSO("浓缩咖啡", "☕", CoffeeCategory.ESPRESSO, 50, 80, 63, 30),
    AMERICANO("美式咖啡", "☕", CoffeeCategory.ESPRESSO, 50, 80, 63, 240),
    LATTE("拿铁", "🥛", CoffeeCategory.ESPRESSO, 50, 80, 63, 300),
    CAPPUCCINO("卡布奇诺", "☕", CoffeeCategory.ESPRESSO, 50, 80, 63, 180),
    FLAT_WHITE("馥芮白", "☕", CoffeeCategory.ESPRESSO, 100, 150, 130, 200),
    MOCHA("摩卡", "🍫", CoffeeCategory.ESPRESSO, 50, 80, 63, 300),
    MACCHIATO("玛奇朵", "☕", CoffeeCategory.ESPRESSO, 50, 80, 63, 60),
    PICCOLO("短笛", "☕", CoffeeCategory.ESPRESSO, 50, 80, 63, 100),
    LONG_BLACK("长黑", "☕", CoffeeCategory.ESPRESSO, 50, 80, 63, 240),

    // ===== 手冲/滴滤系列 =====
    POUR_OVER("手冲咖啡", "🫖", CoffeeCategory.MANUAL, 80, 120, 95, 250),
    FRENCH_PRESS("法压壶", "🫖", CoffeeCategory.MANUAL, 60, 100, 80, 250),
    AEROPRESS("爱乐压", "🫖", CoffeeCategory.MANUAL, 40, 80, 60, 200),
    SIPHON("虹吸壶", "⚗️", CoffeeCategory.MANUAL, 60, 100, 80, 200),
    MOKA("摩卡壶", "🫖", CoffeeCategory.MANUAL, 80, 130, 100, 150),
    COLD_BREW("冷萃", "🧊", CoffeeCategory.MANUAL, 100, 200, 150, 300),
    DRIP("滴滤咖啡", "☕", CoffeeCategory.MANUAL, 80, 120, 95, 250),

    // ===== 冰咖啡系列 =====
    ICED_AMERICANO("冰美式", "🧊", CoffeeCategory.ICED, 50, 80, 63, 300),
    ICED_LATTE("冰拿铁", "🧊", CoffeeCategory.ICED, 50, 80, 63, 350),
    ICED_MOCHA("冰摩卡", "🧊", CoffeeCategory.ICED, 50, 80, 63, 350),
    AFFOGATO("阿芙佳朵", "🍨", CoffeeCategory.ICED, 50, 80, 63, 150),
    SPARKLING("气泡咖啡", "🫧", CoffeeCategory.ICED, 40, 70, 55, 300),

    // ===== 特色咖啡 =====
    TURKISH("土耳其咖啡", "🫖", CoffeeCategory.SPECIALTY, 50, 100, 80, 60),
    VIETNAMESE("越南咖啡", "🇻🇳", CoffeeCategory.SPECIALTY, 80, 120, 100, 120),
    IRISH("爱尔兰咖啡", "🥃", CoffeeCategory.SPECIALTY, 50, 80, 63, 200),
    VIENNESE("维也纳咖啡", "🇦🇹", CoffeeCategory.SPECIALTY, 50, 80, 63, 200),
    YUNNAN("云南咖啡", "🇨🇳", CoffeeCategory.SPECIALTY, 60, 100, 80, 250),
    OTHER("其他", "☕", CoffeeCategory.SPECIALTY, 0, 200, 80, 200);

    companion object {
        fun getByCategory(category: CoffeeCategory): List<CoffeeType> {
            return values().filter { it.category == category }
        }
    }
}

enum class CoffeeCategory(val displayName: String, val emoji: String) {
    ESPRESSO("意式浓缩", "☕"),
    MANUAL("手冲/滴滤", "🫖"),
    ICED("冰咖啡", "🧊"),
    SPECIALTY("特色咖啡", "🌍")
}

/**
 * 咖啡饮用记录
 */
data class CoffeeRecord(
    val id: Long = System.currentTimeMillis(),
    val coffeeType: String = CoffeeType.AMERICANO.name,
    val amountMl: Int = 240,
    val caffeineMg: Int = 63,
    val timestamp: Long = System.currentTimeMillis(),
    val date: String = java.time.LocalDate.now().toString(),
    val note: String = "",
    val rating: Int = 3,  // 1-5 评分
    val scene: CoffeeScene = CoffeeScene.OTHER
) {
    fun calcCaffeine(): Int = caffeineMg
}

/**
 * 饮用场景
 */
enum class CoffeeScene(val displayName: String, val emoji: String) {
    MORNING("早晨", "🌅"),
    WORK("工作", "💼"),
    STUDY("学习", "📚"),
    SOCIAL("社交", "👥"),
    AFTERNOON("午后", "☀️"),
    EVENING("晚间", "🌙"),
    CAFE("咖啡馆", "🏠"),
    OFFICE("办公室", "🏢"),
    OTHER("其他", "📍")
}

/**
 * 用户设置
 */
data class UserSettings(
    val dailyCaffeineTargetMg: Int = 200,  // 每日咖啡因上限 mg（建议400mg安全上限）
    val targetEnabled: Boolean = true,      // 是否启用咖啡因上限提醒
    val weightKg: Float = 70f,
    val showCaffeineWarning: Boolean = true
)

/**
 * 每日咖啡统计
 */
data class DailyCoffeeSummary(
    val date: String = java.time.LocalDate.now().toString(),
    val totalMl: Int = 0,
    val totalCaffeineMg: Int = 0,
    val drinkCount: Int = 0,
    val records: List<CoffeeRecord> = emptyList()
) {
    val isOverLimit: Boolean get() = totalCaffeineMg > 200  // 超过建议上限
    val progressPercent: Float get() = (totalCaffeineMg / 200f * 100).coerceIn(0f, 150f)
}
