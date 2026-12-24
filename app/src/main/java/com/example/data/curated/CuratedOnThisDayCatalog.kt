package com.example.data.curated

import com.example.model.DataSourceType
import com.example.model.EventCategory
import com.example.model.HistoricalEvent

/**
 * Curated offline-first Chinese world history highlights so every launch and date
 * renders rich, accurate museum-grade records instantaneously (0 ms first-paint),
 * seamlessly enriched by live Wikimedia REST API data cached in Room.
 */
object CuratedOnThisDayCatalog {

    private val flagshipEvents: List<HistoricalEvent> = listOf(
        // December 23 (Today's highlights)
        HistoricalEvent(
            id = "curated_12_23_1947",
            month = 12,
            day = 23,
            year = 1947,
            title = "人类历史上第一只晶体管在贝尔实验室诞生",
            summary = "约翰·巴丁、沃尔特·布拉顿与威廉·肖克利在贝尔实验室成功演示了世界上第一个点接触晶体管。这一微小的半导体器件彻底替代了庞大脆弱的真空管，直接引爆了现代计算机、智能手机与人工智能的信息革命。",
            category = EventCategory.EVENT,
            articleUrl = "https://zh.wikipedia.org/wiki/%E6%99%B6%E4%BD%93%E7%AE%A1",
            region = "科技革命",
            source = DataSourceType.CURATED_ARCHIVE
        ),
        HistoricalEvent(
            id = "curated_12_23_1888",
            month = 12,
            day = 23,
            year = 1888,
            title = "梵高在法国阿尔勒经历割耳事件",
            summary = "后印象派大师文森特·梵高在法国南部小镇阿尔勒与保罗·高更发生激烈艺术理念冲突后陷入精神危机。此后他在圣雷米疗养期间创作出《星月夜》等震撼世界的传世巨作，重塑了人类观察光与色彩的方式。",
            category = EventCategory.EVENT,
            articleUrl = "https://zh.wikipedia.org/wiki/%E6%96%87%E6%A3%AE%E7%89%B9%C2%B7%E6%A2%B5%E9%AB%98",
            region = "欧洲艺术",
            source = DataSourceType.CURATED_ARCHIVE
        ),
        HistoricalEvent(
            id = "curated_12_23_1954",
            month = 12,
            day = 23,
            year = 1954,
            title = "人类首例成功人体器官移植手术完成",
            summary = "约瑟夫·默里医生团队在波士顿彼得·本特·布里格姆医院，成功在同卵双胞胎之间完成了世界首例肾脏移植手术。默里因此荣获1990年诺贝尔生理学或医学奖，开启了现代移植医学的新纪元。",
            category = EventCategory.EVENT,
            articleUrl = "https://zh.wikipedia.org/wiki/%E5%99%A8%E5%AE%98%E7%A7%BB%E6%A4%8D",
            region = "现代医学",
            source = DataSourceType.CURATED_ARCHIVE
        ),
        HistoricalEvent(
            id = "curated_12_23_1913",
            month = 12,
            day = 23,
            year = 1913,
            title = "《联邦储备法案》签署，美联储正式成立",
            summary = "美国总统伍德罗·威尔逊签署《联邦储备法案》，建立美国联邦储备系统，重塑了20世纪乃至当代全球金融体系与货币政策框架。",
            category = EventCategory.EVENT,
            articleUrl = "https://zh.wikipedia.org/wiki/%E8%81%94%E9%82%A6%E5%82%A8%E5%A4%87%E7%B3%BB%E7%BB%9F",
            region = "经济金融",
            source = DataSourceType.CURATED_ARCHIVE
        ),
        HistoricalEvent(
            id = "curated_12_23_1790",
            month = 12,
            day = 23,
            year = 1790,
            title = "破译古埃及象形文字的天才商博良诞生",
            summary = "法国语言学家让-弗朗索瓦·商博良出生。他凭借对罗塞塔石碑的惊人洞察，成功破译沉睡千年的古埃及圣书体象形文字，让失落的法老文明重新向现代世界开口说话。",
            category = EventCategory.BIRTH,
            articleUrl = "https://zh.wikipedia.org/wiki/%E8%AE%A9-%E5%BC%97%E6%9C%97%E7%B4%A2%E7%93%A6%C2%B7%E5%95%86%E5%8D%9A%E8%89%AF",
            region = "考古发现",
            source = DataSourceType.CURATED_ARCHIVE
        ),
        HistoricalEvent(
            id = "curated_12_23_1986",
            month = 12,
            day = 23,
            year = 1986,
            title = "「旅行者号」飞机完成人类首次不着陆不加油环球飞行",
            summary = "迪克·鲁坦与珍娜·耶格尔驾驶超轻复合材料飞机「旅行者号」降落于爱德华兹空军基地，历经9天3分钟、飞行超过40,000公里，创造了航空史上的壮举。",
            category = EventCategory.EVENT,
            articleUrl = "https://zh.wikipedia.org/wiki/%E6%97%85%E8%A1%8C%E8%80%85%E5%8F%B7_(%E9%A3%9E%E6%9C%BA)",
            region = "航空探索",
            source = DataSourceType.CURATED_ARCHIVE
        ),
        HistoricalEvent(
            id = "curated_12_23_619",
            month = 12,
            day = 23,
            year = 619,
            title = "东罗马皇帝希拉克略与阿瓦尔汗国达成战略停战",
            summary = "面对波斯萨珊王朝与北方游牧势力的两线夹击，拜占庭帝国通过外交博弈稳住巴尔干防线，为随后收复小亚细亚与埃及赢得了宝贵喘息空间，此时东方大唐刚刚建国一年。",
            category = EventCategory.EVENT,
            articleUrl = "https://zh.wikipedia.org/wiki/%E5%B8%8C%E6%8B%89%E5%85%8B%E7%95%A5",
            region = "拜占庭史",
            source = DataSourceType.CURATED_ARCHIVE
        ),
        HistoricalEvent(
            id = "curated_12_23_1972",
            month = 12,
            day = 23,
            year = 1972,
            title = "苏联航空设计巨匠图波列夫逝世",
            summary = "著名飞机设计师安德烈·图波列夫逝世。他一生主持设计了超过百款飞机，推动了20世纪喷气式民航与远程航空工程的跨越式发展。",
            category = EventCategory.DEATH,
            articleUrl = "https://zh.wikipedia.org/wiki/%E5%AE%89%E5%BE%B7%E7%83%88%C2%B7%E5%9B%BE%E6%B3%A2%E5%88%97%E5%A4%AB",
            region = "航空工业",
            source = DataSourceType.CURATED_ARCHIVE
        ),
        // Iconic landmark events across other months for instant Time Machine previews
        HistoricalEvent(
            id = "curated_7_20_1969",
            month = 7,
            day = 20,
            year = 1969,
            title = "阿波罗11号登月：人类首次踏上地外天体",
            summary = "尼尔·阿姆斯特朗走出登月舱「鹰号」，在月球静海留下人类第一枚脚印，并说出载入史册的名言：「这是我个人的一小步，却是人类的一大步。」",
            category = EventCategory.EVENT,
            articleUrl = "https://zh.wikipedia.org/wiki/%E9%98%BF%E6%B3%A2%E7%BD%9711%E5%8F%B7",
            region = "星辰大海",
            source = DataSourceType.CURATED_ARCHIVE
        ),
        HistoricalEvent(
            id = "curated_10_12_1492",
            month = 10,
            day = 12,
            year = 1492,
            title = "哥伦布船队抵达美洲巴哈马群岛",
            summary = "克里斯托弗·哥伦布率领三艘帆船横渡大西洋抵达美洲大陆外缘，旧大陆与新大陆自冰河时代分离后重新联通，触发全球物种大交换与大航海时代。",
            category = EventCategory.EVENT,
            articleUrl = "https://zh.wikipedia.org/wiki/%E5%85%8B%E9%87%8C%E6%96%AF%E6%89%98%E5%BC%97%C2%B7%E5%93%A5%E4%BC%A6%E5%B8%83",
            region = "大航海时代",
            source = DataSourceType.CURATED_ARCHIVE
        ),
        HistoricalEvent(
            id = "curated_5_29_1453",
            month = 5,
            day = 29,
            year = 1453,
            title = "君士坦丁堡陷落，千年拜占庭帝国谢幕",
            summary = "奥斯曼苏丹穆罕默德二世攻克君士坦丁堡，东罗马帝国灭亡。大批希腊学者携古典文献西迁意大利，催化文艺复兴高潮，并迫使欧洲探险家开辟通往东方的新航路。",
            category = EventCategory.EVENT,
            articleUrl = "https://zh.wikipedia.org/wiki/%E5%90%9B%E5%A3%AB%E5%9D%A6%E4%B8%81%E5%A0%A1%E7%9A%84%E9%99%B7%E8%90%BD",
            region = "欧亚转折",
            source = DataSourceType.CURATED_ARCHIVE
        ),
        HistoricalEvent(
            id = "curated_12_25_1642",
            month = 12,
            day = 25,
            year = 1642,
            title = "近代物理学奠基人艾萨克·牛顿诞生（儒略历）",
            summary = "艾萨克·牛顿出生于英格兰伍尔索普庄园。他以《自然哲学的数学原理》统一了天体与地面的力学规律，并创立微积分，点亮了整个科学革命的灯塔。",
            category = EventCategory.BIRTH,
            articleUrl = "https://zh.wikipedia.org/wiki/%E8%89%BE%E8%90%A8%E5%85%8B%C2%B7%E7%89%9B%E9%A1%BF",
            region = "科学革命",
            source = DataSourceType.CURATED_ARCHIVE
        ),
        HistoricalEvent(
            id = "curated_12_24_1968",
            month = 12,
            day = 24,
            year = 1968,
            title = "阿波罗8号拍下震撼人类的《地出》照片",
            summary = "阿波罗8号成为人类首艘绕月飞行的载人飞船。宇航员威廉·安德斯从荒凉的月球地平线升起处拍下湛蓝脆弱的地球，彻底唤醒了全人类的全球生态与命运共同体意识。",
            category = EventCategory.EVENT,
            articleUrl = "https://zh.wikipedia.org/wiki/%E5%9C%B0%E5%87%BA",
            region = "深空探索",
            source = DataSourceType.CURATED_ARCHIVE
        ),
        HistoricalEvent(
            id = "curated_12_22_1885",
            month = 12,
            day = 22,
            year = 1885,
            title = "伊藤博文出任日本首任内阁总理大臣",
            summary = "明治维新进入制度成型期，日本废除太政官制并确立近代内阁制度，深刻影响了19世纪末东亚格局的演进。",
            category = EventCategory.EVENT,
            articleUrl = "https://zh.wikipedia.org/wiki/%E4%BC%8A%E8%97%A4%E5%8D%9A%E6%96%87",
            region = "东亚近代",
            source = DataSourceType.CURATED_ARCHIVE
        )
    )

    private val timelessBenchmarks: List<HistoricalEvent> = listOf(
        HistoricalEvent(
            id = "benchmark_221bce",
            month = 0,
            day = 0,
            year = -221,
            title = "秦始皇统一六国，建立大一统郡县制帝国",
            summary = "嬴政扫平六国、书同文车同轨、统一度量衡与货币，奠定了此后两千余年中华文明疆域与国家治理体系的根本格局。",
            category = EventCategory.EVENT,
            articleUrl = "https://zh.wikipedia.org/wiki/%E7%A7%A6%E7%81%AD%E5%85%AD%E5%9B%BD%E4%B9%8B%E6%88%98",
            region = "华夏纪元",
            source = DataSourceType.CURATED_ARCHIVE
        ),
        HistoricalEvent(
            id = "benchmark_105ce",
            month = 0,
            day = 0,
            year = 105,
            title = "东汉蔡伦改进造纸术，知识传播迎来革命",
            summary = "蔡伦总结前人经验，以树皮、麻头、破布和渔网造出轻便廉价的「蔡侯纸」。造纸术沿丝绸之路西传中亚与欧洲，成为人类文明保存与爆发的核心载体。",
            category = EventCategory.EVENT,
            articleUrl = "https://zh.wikipedia.org/wiki/%E8%94%A1%E4%BC%A6",
            region = "科技发明",
            source = DataSourceType.CURATED_ARCHIVE
        ),
        HistoricalEvent(
            id = "benchmark_1405ce",
            month = 0,
            day = 0,
            year = 1405,
            title = "郑和率领庞大宝船舰队七下西洋",
            summary = "明成祖派遣郑和率领二万余人、两百余艘巨型宝船从刘家港启航，远航东南亚、印度洋直至非洲东岸，展现了古代东亚巅峰的航海与造船实力。",
            category = EventCategory.EVENT,
            articleUrl = "https://zh.wikipedia.org/wiki/%E9%83%91%E5%92%8C%E4%B8%8B%E8%A5%BF%E6%B4%8B",
            region = "海上丝路",
            source = DataSourceType.CURATED_ARCHIVE
        ),
        HistoricalEvent(
            id = "benchmark_1440ce",
            month = 0,
            day = 0,
            year = 1440,
            title = "古腾堡金属活字印刷机问世，引爆欧洲知识革命",
            summary = "继中国北宋毕昇发明泥活字四百年后，约翰内斯·古腾堡在美因茨研制成机械金属活字印刷机，令书籍成本骤降，直接点燃了文艺复兴、宗教改革与科学启蒙。",
            category = EventCategory.EVENT,
            articleUrl = "https://zh.wikipedia.org/wiki/%E7%BA%A6%E7%BF%B0%E5%86%85%E6%96%AF%C2%B7%E5%8F%A4%E6%BB%95%E5%A0%A1",
            region = "欧洲启蒙",
            source = DataSourceType.CURATED_ARCHIVE
        ),
        HistoricalEvent(
            id = "benchmark_1776ce",
            month = 0,
            day = 0,
            year = 1776,
            title = "瓦特改良蒸汽机投入商用，工业革命轰鸣启幕",
            summary = "詹姆斯·瓦特与马修·博尔顿合作推出的高效冷凝式蒸汽机彻底打破人力与水力桎梏，将人类社会从数千年农业文明推入机器大生产时代。",
            category = EventCategory.EVENT,
            articleUrl = "https://zh.wikipedia.org/wiki/%E8%A9%B9%E5%A7%86%E6%96%AF%C2%B7%E7%93%A6%E7%89%B9",
            region = "工业时代",
            source = DataSourceType.CURATED_ARCHIVE
        ),
        HistoricalEvent(
            id = "benchmark_1989ce",
            month = 0,
            day = 0,
            year = 1989,
            title = "蒂姆·伯纳斯-李提出万维网（World Wide Web）构想",
            summary = "在欧洲核子研究中心（CERN），蒂姆·伯纳斯-李提交了基于超文本的全球信息互联提案，并免费向全人类开放协议，铸就了今天的数字地球村。",
            category = EventCategory.EVENT,
            articleUrl = "https://zh.wikipedia.org/wiki/%E4%B8%87%E7%BB%B4%E7%BD%91",
            region = "数字纪元",
            source = DataSourceType.CURATED_ARCHIVE
        )
    )

    fun getCuratedEventsForDate(month: Int, day: Int): List<HistoricalEvent> {
        val exact = flagshipEvents.filter { it.month == month && it.day == day }
        if (exact.isNotEmpty()) return exact.sortedByDescending { it.year }

        // If user travels to a date before live Wikipedia responds or offline, provide
        // deterministically selected world-history benchmarks paired with this calendar slot.
        val seed = (month * 31 + day)
        return timelessBenchmarks.mapIndexed { idx, item ->
            item.copy(
                id = "curated_fallback_${month}_${day}_${idx}",
                month = month,
                day = day
            )
        }.sortedByDescending { (it.year + seed) % 7 + it.year }
    }

    fun findCuratedById(id: String): HistoricalEvent? {
        return flagshipEvents.firstOrNull { it.id == id }
            ?: timelessBenchmarks.firstOrNull { id.startsWith(it.id) }
    }
}
