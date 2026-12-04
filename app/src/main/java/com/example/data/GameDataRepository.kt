package com.example.data

import com.example.domain.ActionPreset
import com.example.domain.CampaignEndingCode
import com.example.domain.CampaignEndingInfo
import com.example.domain.CityControlStatus
import com.example.domain.CityProjectTemplate
import com.example.domain.CommandActionId
import com.example.domain.CommandButtonSpec
import com.example.domain.CrisisOption
import com.example.domain.GovernanceStats
import com.example.domain.MapResourceType
import com.example.domain.MetricLine
import com.example.domain.MinistryBudgetLine
import com.example.domain.StateBudgetSummary
import com.example.domain.SuddenCrisis
import com.example.domain.YemenMapCity

object GameDataRepository {

  private val arabicMonths =
    listOf(
      "يناير",
      "فبراير",
      "مارس",
      "أبريل",
      "مايو",
      "يونيو",
      "يوليو",
      "أغسطس",
      "سبتمبر",
      "أكتوبر",
      "نوفمبر",
      "ديسمبر",
    )

  fun formatMonthLabel(monthNumber: Int): String {
    val safeMonth = monthNumber.coerceAtLeast(1)
    val zeroBased = safeMonth - 1
    val monthName = arabicMonths[zeroBased % 12]
    val year = 2026 + (zeroBased / 12)
    return "$monthName $year"
  }

  // الصفحة الرئيسية: 4 صفوف × 3 أزرار
  val mainPageButtons: List<CommandButtonSpec> =
    listOf(
      // الصف الأول
      CommandButtonSpec(CommandActionId.INTERIOR, "وزارة الداخلية", "الأمن الداخلي"),
      CommandButtonSpec(CommandActionId.FINANCE, "وزارة المالية", "الميزانية والخزينة"),
      CommandButtonSpec(CommandActionId.DEFENSE, "وزارة الدفاع", "القوات المسلحة"),
      // الصف الثاني
      CommandButtonSpec(CommandActionId.GOVERNORATES, "المحافظات", "الإدارة المحلية"),
      CommandButtonSpec(CommandActionId.RESOURCES, "الموارد", "الثروات الوطنية"),
      CommandButtonSpec(CommandActionId.PEOPLE, "الشعب", "شؤون المواطنين"),
      // الصف الثالث
      CommandButtonSpec(CommandActionId.ECONOMY, "الاقتصاد", "النمو والاستثمار"),
      CommandButtonSpec(CommandActionId.ELECTRICITY, "الكهرباء", "محطات الطاقة"),
      CommandButtonSpec(CommandActionId.WATER, "المياه", "الشبكات والسدود"),
      // الصف الرابع
      CommandButtonSpec(CommandActionId.HEALTH, "الصحة", "المستشفيات والطوارئ"),
      CommandButtonSpec(CommandActionId.EDUCATION, "التعليم", "المدارس والجامعات"),
      CommandButtonSpec(CommandActionId.SERVICES, "الخدمات", "البنية والبلديات"),
    )

  // الصفحة الثانية: 4 أقسام أزرار + قسم المنجزات
  val sovereignButtons: List<CommandButtonSpec> =
    listOf(
      CommandButtonSpec(CommandActionId.FOREIGN_AFFAIRS, "الخارجية", "وزارات السيادة"),
      CommandButtonSpec(CommandActionId.JUSTICE, "العدل", "وزارات السيادة"),
      CommandButtonSpec(CommandActionId.SECURITY, "الأمن", "وزارات السيادة"),
      CommandButtonSpec(CommandActionId.PRESIDENTIAL_COUNCIL, "المجلس الرئاسي", "وزارات السيادة"),
    )

  val economyButtons: List<CommandButtonSpec> =
    listOf(
      CommandButtonSpec(CommandActionId.OIL, "النفط", "وزارات الاقتصاد"),
      CommandButtonSpec(CommandActionId.AGRICULTURE, "الزراعة", "وزارات الاقتصاد"),
      CommandButtonSpec(CommandActionId.TRADE, "التجارة", "وزارات الاقتصاد"),
      CommandButtonSpec(CommandActionId.TRANSPORT, "النقل", "وزارات الاقتصاد"),
      CommandButtonSpec(CommandActionId.TELECOM, "الاتصالات", "وزارات الاقتصاد"),
      CommandButtonSpec(CommandActionId.TOURISM, "السياحة", "وزارات الاقتصاد"),
    )

  val peopleButtons: List<CommandButtonSpec> =
    listOf(
      CommandButtonSpec(CommandActionId.SOCIAL_AFFAIRS, "الشؤون الاجتماعية", "وزارات الشعب"),
      CommandButtonSpec(CommandActionId.ENDOWMENTS, "الأوقاف", "وزارات الشعب"),
      CommandButtonSpec(CommandActionId.YOUTH, "الشباب", "وزارات الشعب"),
      CommandButtonSpec(CommandActionId.MEDIA, "الإعلام", "وزارات الشعب"),
      CommandButtonSpec(CommandActionId.ENVIRONMENT, "البيئة", "وزارات الشعب"),
      CommandButtonSpec(CommandActionId.EXPATRIATES, "المغتربين", "وزارات الشعب"),
    )

  val ordersButtons: List<CommandButtonSpec> =
    listOf(
      CommandButtonSpec(CommandActionId.TAKE_DECISION, "اتخذ قرار", "الأوامر والقرارات"),
      CommandButtonSpec(CommandActionId.NEGOTIATIONS, "مفاوضات", "الأوامر والقرارات"),
      CommandButtonSpec(CommandActionId.MILITARY_ORDERS, "أوامر عسكرية", "الأوامر والقرارات"),
      CommandButtonSpec(CommandActionId.PROJECTS, "مشاريع", "الأوامر والقرارات"),
      CommandButtonSpec(CommandActionId.STOP_PROJECT, "إيقاف مشروع", "الأوامر والقرارات"),
      CommandButtonSpec(CommandActionId.ALTERNATIVE_PLAN, "خطة بديلة", "الأوامر والقرارات"),
    )

  val allButtonSpecs: Map<CommandActionId, CommandButtonSpec> =
    (mainPageButtons + sovereignButtons + economyButtons + peopleButtons + ordersButtons).associateBy { it.id }

  val initialCityControllers: Map<String, CityControlStatus> =
    mapOf(
      "aden" to CityControlStatus.STATE,
      "marib" to CityControlStatus.STATE,
      "mukalla" to CityControlStatus.STATE,
      "hadhramaut" to CityControlStatus.STATE,
      "taiz" to CityControlStatus.CONTESTED,
      "hudaydah" to CityControlStatus.CONTESTED,
      "sanaa" to CityControlStatus.OPPOSITION,
    )

  val yemenMapCities: List<YemenMapCity> =
    listOf(
      YemenMapCity(
        id = "hudaydah",
        name = "الحديدة",
        normalizedX = 0.16f,
        normalizedY = 0.50f,
        resourceLabel = "ميناء ⚓",
        resourceType = MapResourceType.PORT,
        population = "2,500,000 نسمة",
        statusNote = "ميناء استراتيجي على البحر الأحمر ومركز تجاري وزراعي.",
        controller = CityControlStatus.CONTESTED,
      ),
      YemenMapCity(
        id = "sanaa",
        name = "صنعاء",
        normalizedX = 0.25f,
        normalizedY = 0.42f,
        resourceLabel = "زراعة 🌾",
        resourceType = MapResourceType.CAPITAL,
        population = "3,450,000 نسمة",
        statusNote = "العاصمة التاريخية ومركز الثقل الإداري والزراعي في المرتفعات.",
        controller = CityControlStatus.OPPOSITION,
      ),
      YemenMapCity(
        id = "taiz",
        name = "تعز",
        normalizedX = 0.23f,
        normalizedY = 0.67f,
        resourceLabel = "زراعة 🌾",
        resourceType = MapResourceType.AGRICULTURE,
        population = "3,100,000 نسمة",
        statusNote = "محافظة ذات كثافة سكانية عالية وموقع حيوي بين الشمال والجنوب.",
        controller = CityControlStatus.CONTESTED,
      ),
      YemenMapCity(
        id = "marib",
        name = "مأرب",
        normalizedX = 0.39f,
        normalizedY = 0.39f,
        resourceLabel = "نفط 🛢️",
        resourceType = MapResourceType.OIL,
        population = "490,000 نسمة",
        statusNote = "حقول النفط والغاز والطاقة الوطنية وسد مأرب الاستراتيجي.",
        controller = CityControlStatus.STATE,
      ),
      YemenMapCity(
        id = "aden",
        name = "عدن",
        normalizedX = 0.32f,
        normalizedY = 0.80f,
        resourceLabel = "ميناء ⚓",
        resourceType = MapResourceType.PORT,
        population = "1,200,000 نسمة",
        statusNote = "الميناء البحري الرئيسي وبوابة التجارة الدولية في خليج عدن.",
        controller = CityControlStatus.STATE,
      ),
      YemenMapCity(
        id = "mukalla",
        name = "المكلا",
        normalizedX = 0.59f,
        normalizedY = 0.66f,
        resourceLabel = "ميناء ⚓",
        resourceType = MapResourceType.PORT,
        population = "620,000 نسمة",
        statusNote = "عاصمة ساحل حضرموت وميناء تجاري ونفطي مهم على بحر العرب.",
        controller = CityControlStatus.STATE,
      ),
      YemenMapCity(
        id = "hadhramaut",
        name = "حضرموت",
        normalizedX = 0.66f,
        normalizedY = 0.37f,
        resourceLabel = "نفط 🛢️ • زراعة 🌾",
        resourceType = MapResourceType.OIL,
        population = "1,560,000 نسمة",
        statusNote = "أكبر محافظات الجمهورية مساحةً، غنية بالنفط والزراعة في الوادي.",
        controller = CityControlStatus.STATE,
      ),
    )

  fun buildMapCities(
    cityControllers: Map<String, CityControlStatus>,
    builtProjectKeys: List<String>,
  ): List<YemenMapCity> {
    return yemenMapCities.map { base ->
      val controller = cityControllers[base.id] ?: base.controller
      val builtForCity =
        builtProjectKeys
          .filter { it.startsWith("${base.id}:") }
          .map { it.substringAfter(":") }
      base.copy(controller = controller, builtProjectIds = builtForCity)
    }
  }

  val cityProjectTemplates: List<CityProjectTemplate> =
    listOf(
      CityProjectTemplate(
        id = "solar_grid",
        title = "محطة طاقة شمسية محلية",
        description = "يرفع تغطية الكهرباء 8% ويزيد رضا المواطنين.",
        costMillions = 180,
        monthlyIncomeBonus = 35,
        stabilityDelta = 4,
        satisfactionDelta = 7,
        electricityDelta = 8,
      ),
      CityProjectTemplate(
        id = "water_network",
        title = "شبكة مياه وتحلية",
        description = "يرفع تغطية المياه 9% ويحسن الاستقرار الخدمي.",
        costMillions = 150,
        monthlyIncomeBonus = 20,
        stabilityDelta = 4,
        satisfactionDelta = 6,
        waterDelta = 9,
      ),
      CityProjectTemplate(
        id = "trade_port_oil",
        title = "تطوير الموارد والإنتاج",
        description = "يزيد الدخل الشهري بمقدار 95 مليون وإنتاج النفط.",
        costMillions = 240,
        monthlyIncomeBonus = 95,
        stabilityDelta = 3,
        satisfactionDelta = 3,
        oilBonusK = 8,
      ),
      CityProjectTemplate(
        id = "security_hub",
        title = "مركز أمني وحماية الطرق",
        description = "يرفع الأمن الميداني 8% ويحصّن المحافظة.",
        costMillions = 140,
        monthlyIncomeBonus = 15,
        stabilityDelta = 6,
        satisfactionDelta = 3,
        securityDelta = 8,
      ),
    )

  fun getProjectTitle(projectId: String): String =
    cityProjectTemplates.firstOrNull { it.id == projectId }?.title ?: projectId

  val suddenCrises: List<SuddenCrisis> =
    listOf(
      SuddenCrisis(
        id = "crisis_power_blackout",
        title = "أزمة انقطاع الكهرباء الصيفية",
        categoryLabel = "طوارئ الطاقة والخدمات",
        description = "توقفت عدة مولدات رئيسية بسبب نفاد الوقود وارتفاع الأحمال في المحافظات الساحلية.",
        urgentNote = "استمرار الانقطاع يهدد رضا الشعب والاستقرار الخدمي.",
        options =
          listOf(
            CrisisOption(
              id = "power_emergency_fuel",
              title = "تمويل شحنة وقود عاجلة (210 مليون)",
              description = "إعادة تشغيل المحطات خلال ساعات وتهدئة الشارع.",
              treasuryDelta = -210,
              stabilityDelta = 5,
              satisfactionDelta = 8,
              electricityDelta = 10,
              outcomeSummary = "عادت المحطات للعمل السريع وارتفع رضا المواطنين في المدن.",
            ),
            CrisisOption(
              id = "power_load_sharing",
              title = "تطبيق خطة تقنين طارئة",
              description = "يوفر الخزينة لكنه يثير استياءً مؤقتاً.",
              treasuryDelta = -40,
              stabilityDelta = -3,
              satisfactionDelta = -7,
              electricityDelta = -4,
              outcomeSummary = "حُفظت السيولة المالية مقابل تراجع مؤقت في رضا المواطنين.",
            ),
            CrisisOption(
              id = "power_solar_bridge",
              title = "تحويل خطوط الطاقة من مأرب ودعم المستشفيات",
              description = "حل متوازن يركز على المرافق الحيوية.",
              treasuryDelta = -120,
              stabilityDelta = 3,
              satisfactionDelta = 4,
              electricityDelta = 5,
              healthDelta = 3,
              outcomeSummary = "تم تأمين الكهرباء للمستشفيات والمرافق الأساسية بكفاءة.",
            ),
          ),
      ),
      SuddenCrisis(
        id = "crisis_currency_pressure",
        title = "ضغط حاد على العملة والأسعار",
        categoryLabel = "أزمة اقتصادية طارئة",
        description = "مضاربات في سوق الصرف ترفع أسعار المواد الغذائية وتضغط على القوة الشرائية.",
        urgentNote = "يتطلب تدخلاً مالياً ورقابياً فورياً.",
        options =
          listOf(
            CrisisOption(
              id = "fx_central_bank",
              title = "ضخ وديعة نقدية في البنك المركزي (260 مليون)",
              description = "يثبت سعر الصرف ويعيد ثقة الأسواق.",
              treasuryDelta = -260,
              stabilityDelta = 7,
              satisfactionDelta = 9,
              peaceDelta = 2,
              outcomeSummary = "استقر سعر الصرف وتراجعت أسعار السلع الأساسية فوراً.",
            ),
            CrisisOption(
              id = "fx_interior_crackdown",
              title = "حملة رقابية أمنية على المضاربين",
              description = "يضبط السوق بتكلفة محدودة عبر وزارة الداخلية.",
              treasuryDelta = -70,
              stabilityDelta = 4,
              satisfactionDelta = 3,
              securityDelta = 5,
              outcomeSummary = "أغلقت شبكات المضاربة غير المرخصة وتحسن الانضباط السوقي.",
            ),
            CrisisOption(
              id = "fx_merchant_pact",
              title = "اتفاق توريد مباشر مع التجار والمغتربين",
              description = "يعزز الاحتياطي بالعملة الصعبة.",
              treasuryDelta = 110,
              stabilityDelta = 3,
              satisfactionDelta = 2,
              peaceDelta = 3,
              outcomeSummary = "تدفق التمويل التجاري وخفّت حدة التقلبات المالية.",
            ),
          ),
      ),
      SuddenCrisis(
        id = "crisis_red_sea_tension",
        title = "توترات ملاحية قرب مضيق باب المندب",
        categoryLabel = "أزمة أمنية ودبلوماسية",
        description = "تهديدات متزايدة في الممرات البحرية تبطئ حركة السفن التجارية وتؤخر الإيرادات الجمركية.",
        urgentNote = "خيارك يحدد مسار التصعيد أو التهدئة الدبلوماسية.",
        options =
          listOf(
            CrisisOption(
              id = "sea_diplomatic_corridor",
              title = "إطلاق مبادرة ممرات آمنة برعاية دولية",
              description = "يدعم السلام ويحافظ على التجارة.",
              treasuryDelta = -80,
              peaceDelta = 9,
              stabilityDelta = 5,
              satisfactionDelta = 4,
              outcomeSummary = "استعادت السفن عبورها عبر ممرات آمنة وحصدت الحكومة دعماً دبلوماسياً.",
            ),
            CrisisOption(
              id = "sea_naval_patrol",
              title = "تعزيز الدوريات البحرية وحماية الموانئ (190 مليون)",
              description = "يرفع الردع العسكري والأمني فوراً.",
              treasuryDelta = -190,
              militaryDelta = 8,
              securityDelta = 7,
              peaceDelta = -3,
              stabilityDelta = 3,
              outcomeSummary = "أمّنت القوات السواحل والموانئ بكفاءة عالية.",
            ),
            CrisisOption(
              id = "sea_reroute_mukalla",
              title = "تحويل الشحنات مؤقتاً عبر المكلا وعدن",
              description = "يحافظ على الإيرادات دون احتكاك مباشر.",
              treasuryDelta = 80,
              stabilityDelta = 2,
              satisfactionDelta = 1,
              outcomeSummary = "واصلت الموانئ الشرقية استقبال الإمدادات بلا انقطاع.",
            ),
          ),
      ),
      SuddenCrisis(
        id = "crisis_water_drought",
        title = "جفاف موسمي وتراجع مخزون السدود",
        categoryLabel = "طوارئ المياه والزراعة",
        description = "انخفاض منسوب المياه الجوفية يهدد الإمدادات الزراعية ومياه الشرب في تعز والهضبة.",
        urgentNote = "التدخل السريع يحمي المحاصيل والأمن الغذائي.",
        options =
          listOf(
            CrisisOption(
              id = "water_desalination",
              title = "حفر آبار إسعافية وتشغيل وحدات تحلية (170 مليون)",
              description = "يرفع تغطية المياه ويدعم الاستقرار.",
              treasuryDelta = -170,
              waterDelta = 11,
              stabilityDelta = 5,
              satisfactionDelta = 7,
              outcomeSummary = "تأمنت إمدادات المياه للمدن والمناطق الزراعية المتضررة.",
            ),
            CrisisOption(
              id = "water_joint_truce",
              title = "اتفاق مشترك لفتح خطوط المياه بين المحافظات",
              description = "يجمع بين حل الأزمة وتعزيز السلام.",
              treasuryDelta = -60,
              waterDelta = 7,
              peaceDelta = 8,
              satisfactionDelta = 6,
              outcomeSummary = "نجحت الوساطة في فتح القنوات المائية وتخفيف التوتر الإنساني.",
            ),
          ),
      ),
      SuddenCrisis(
        id = "crisis_oil_sabotage",
        title = "محاولة تخريب في خط أنابيب النفط",
        categoryLabel = "طوارئ الموارد والسيادة",
        description = "اعتداء استهدف أنبوب التصدير بين مأرب وحضرموت مما أدى لهبوط مؤقت في الضخ.",
        urgentNote = "حماية الحقول والخطوط تضمن استمرار الدخل الشهري.",
        options =
          listOf(
            CrisisOption(
              id = "oil_rapid_repair",
              title = "فريق صيانة عاجل وطوق أمني مشدد (180 مليون)",
              description = "يستعيد الإنتاج ويرفع الأمن الميداني.",
              treasuryDelta = -180,
              securityDelta = 8,
              militaryDelta = 4,
              stabilityDelta = 5,
              outcomeSummary = "تم إصلاح الأنبوب خلال 24 ساعة وعاد الضخ بكامل طاقته.",
            ),
            CrisisOption(
              id = "oil_tribal_accord",
              title = "اتفاق حماية مجتمعية مع أبناء المنطقة (95 مليون)",
              description = "يضمن الحماية المستدامة بتوافق محلي.",
              treasuryDelta = -95,
              peaceDelta = 6,
              stabilityDelta = 6,
              satisfactionDelta = 5,
              securityDelta = 4,
              outcomeSummary = "تولّت اللجان المحلية والجهات الأمنية تأمين الخط باستقرار تام.",
            ),
          ),
      ),
    )

  fun findCrisisById(crisisId: String?): SuddenCrisis? =
    crisisId?.let { id -> suddenCrises.firstOrNull { it.id == id } }

  fun pickCrisisForMonth(monthNumber: Int, stats: GovernanceStats): SuddenCrisis? {
    if (monthNumber <= 1) return null
    val index =
      when {
        stats.electricityPercent < 45 -> 0
        stats.treasuryMillions < 900 -> 1
        stats.waterPercent < 55 -> 3
        monthNumber % 2 == 0 -> ((monthNumber / 2) % suddenCrises.size)
        else -> return null
      }
    return suddenCrises[index]
  }

  fun evaluateCampaignEnding(
    stats: GovernanceStats,
    cities: List<YemenMapCity>,
  ): CampaignEndingInfo? {
    return when {
      stats.treasuryMillions <= 0 ->
        CampaignEndingInfo(
          code = CampaignEndingCode.ECONOMIC_COLLAPSE,
          title = "انهيار الخزينة الوطنية",
          subtitle = "نفدت موارد الخزينة العامة وتعذر تمويل الرواتب والخدمات الأساسية.",
          badgeLabel = "نهاية اقتصادية",
          isVictory = false,
        )
      stats.stabilityPercent <= 10 || stats.satisfactionPercent <= 10 ->
        CampaignEndingInfo(
          code = CampaignEndingCode.UNREST_COLLAPSE,
          title = "فقدان الاستقرار والثقة الشعبية",
          subtitle = "تراجعت مؤشرات الاستقرار ورضا الشعب إلى الحد الحرج مما أنهى الفترة الرئاسية.",
          badgeLabel = "نهاية أزمة حكم",
          isVictory = false,
        )
      stats.peacePercent >= 90 ->
        CampaignEndingInfo(
          code = CampaignEndingCode.PEACE_VICTORY,
          title = "اتفاق السلام التاريخي",
          subtitle = "نجحت قيادتك في توحيد المسار السياسي وإحلال سلام مستدام في الجمهورية اليمنية.",
          badgeLabel = "انتصار السلام",
          isVictory = true,
        )
      cities.all { it.controller == CityControlStatus.STATE } && stats.militaryReadinessPercent >= 70 ->
        CampaignEndingInfo(
          code = CampaignEndingCode.MILITARY_TRIUMPH,
          title = "بسط السيادة الوطنية الكاملة",
          subtitle = "أصبحت كافة المحافظات الرئيسية تحت إدارة الدولة بجاهزية عسكرية وأمنية عالية.",
          badgeLabel = "انتصار السيادة",
          isVictory = true,
        )
      stats.monthNumber > 24 -> {
        val goodOutcome = stats.successRatePercent >= 65
        CampaignEndingInfo(
          code = CampaignEndingCode.TERM_COMPLETED,
          title = if (goodOutcome) "إتمام الولاية الرئاسية بنجاح" else "نهاية الولاية الرئاسية",
          subtitle =
            if (goodOutcome) {
              "أتممت عامين من القيادة (٢٤ شهراً) بتوازن اقتصادي وأمني مشهود."
            } else {
              "اكتملت مدة الولاية البالغة ٢٤ شهراً وسط تحديات ما تزال قائمة."
            },
          badgeLabel = "التقييم الختامي",
          isVictory = goodOutcome,
        )
      }
      else -> null
    }
  }

  fun endingInfoForCode(code: CampaignEndingCode, stats: GovernanceStats): CampaignEndingInfo =
    when (code) {
      CampaignEndingCode.PEACE_VICTORY ->
        CampaignEndingInfo(
          code = code,
          title = "اتفاق السلام التاريخي",
          subtitle = "نجحت قيادتك في توحيد المسار السياسي وإحلال سلام مستدام في الجمهورية اليمنية.",
          badgeLabel = "انتصار السلام",
          isVictory = true,
        )
      CampaignEndingCode.MILITARY_TRIUMPH ->
        CampaignEndingInfo(
          code = code,
          title = "بسط السيادة الوطنية الكاملة",
          subtitle = "أصبحت كافة المحافظات الرئيسية تحت إدارة الدولة بجاهزية عسكرية وأمنية عالية.",
          badgeLabel = "انتصار السيادة",
          isVictory = true,
        )
      CampaignEndingCode.ECONOMIC_COLLAPSE ->
        CampaignEndingInfo(
          code = code,
          title = "انهيار الخزينة الوطنية",
          subtitle = "نفدت موارد الخزينة العامة وتعذر تمويل الرواتب والخدمات الأساسية.",
          badgeLabel = "نهاية اقتصادية",
          isVictory = false,
        )
      CampaignEndingCode.UNREST_COLLAPSE ->
        CampaignEndingInfo(
          code = code,
          title = "فقدان الاستقرار والثقة الشعبية",
          subtitle = "تراجعت مؤشرات الاستقرار ورضا الشعب إلى الحد الحرج مما أنهى الفترة الرئاسية.",
          badgeLabel = "نهاية أزمة حكم",
          isVictory = false,
        )
      CampaignEndingCode.TERM_COMPLETED -> {
        val goodOutcome = stats.successRatePercent >= 65
        CampaignEndingInfo(
          code = code,
          title = if (goodOutcome) "إتمام الولاية الرئاسية بنجاح" else "نهاية الولاية الرئاسية",
          subtitle = "اكتملت فترة القيادة الرئاسية (٢٤ شهراً) بنجاح عام ${stats.successRatePercent}%.",
          badgeLabel = "التقييم الختامي",
          isVictory = goodOutcome,
        )
      }
    }

  fun getQuickInspectLines(
    id: CommandActionId,
    stats: GovernanceStats,
    cities: List<YemenMapCity> = yemenMapCities,
  ): List<MetricLine> {
    val stateCitiesCount = cities.count { it.controller == CityControlStatus.STATE }
    val frontCitiesCount = cities.count { it.controller != CityControlStatus.STATE }

    return when (id) {
      CommandActionId.FINANCE ->
        listOf(
          MetricLine("كم عندها الآن", "${stats.treasuryMillions} مليون"),
          MetricLine("الدخل اليومي", "${stats.dailyIncomeMillions} مليون"),
          MetricLine("الدخل الشهري", "${stats.monthlyIncomeMillions} مليون"),
          MetricLine("المصروف الشهري", "${stats.monthlyExpenseMillions} مليون"),
          MetricLine("نسبة النقود", "${stats.cashRatioPercent}%"),
          MetricLine("نسبة الخزينة", "${stats.treasuryRatioPercent}%"),
        )
      CommandActionId.DEFENSE ->
        listOf(
          MetricLine("عدد الجنود", "${stats.soldiersCount}"),
          MetricLine("الدبابات", "${stats.tanksCount}"),
          MetricLine("نسبة الجاهزية", "${stats.militaryReadinessPercent}%"),
          MetricLine("الأمن الميداني", "${stats.securityPercent}%"),
        )
      CommandActionId.INTERIOR ->
        listOf(
          MetricLine("الأمن الداخلي", "${stats.securityPercent}%"),
          MetricLine("الاستقرار", "${stats.stabilityPercent}%"),
          MetricLine("المراكز الشرطية", "148 مركزاً فعالاً"),
        )
      CommandActionId.GOVERNORATES ->
        listOf(
          MetricLine("المدن الاستراتيجية", "${cities.size} محاور رئيسية"),
          MetricLine("تحت سيطرة الدولة", "$stateCitiesCount محاور"),
          MetricLine("جبهات وتفاوض", "$frontCitiesCount محاور"),
        )
      CommandActionId.RESOURCES ->
        listOf(
          MetricLine("إنتاج النفط", "${stats.oilProductionBarrelsK} ألف برميل/يوم"),
          MetricLine("الموانئ العاملة", "عدن • الحديدة • المكلا"),
          MetricLine("خطة التنقيب", stats.activeExplorationPlan),
        )
      CommandActionId.PEOPLE ->
        listOf(
          MetricLine("عدد السكان", "32.2 مليون"),
          MetricLine("رضا الشعب", "${stats.satisfactionPercent}%"),
          MetricLine("مؤشر السلام", "${stats.peacePercent}%"),
        )
      CommandActionId.ECONOMY ->
        listOf(
          MetricLine("مؤشر الاقتصاد", "${stats.economyGrowthPercent}%"),
          MetricLine("الخزينة", "${stats.treasuryMillions} مليون"),
          MetricLine("صافي الفائض الشهري", "+${stats.monthlyIncomeMillions - stats.monthlyExpenseMillions} مليون"),
        )
      CommandActionId.ELECTRICITY ->
        listOf(
          MetricLine("تغطية الكهرباء", "${stats.electricityPercent}%"),
          MetricLine("ساعات التشغيل", "${(stats.electricityPercent / 4).coerceIn(6, 22)} ساعة / يومياً"),
          MetricLine("الحاجة للتوسعة", "420 ميجاوات"),
        )
      CommandActionId.WATER ->
        listOf(
          MetricLine("تغطية المياه", "${stats.waterPercent}%"),
          MetricLine("السدود الرئيسية", "مأرب • حسان • تبن"),
          MetricLine("مشاريع التحلية", "3 محطات ساحلية"),
        )
      CommandActionId.HEALTH ->
        listOf(
          MetricLine("جاهزية المستشفيات", "${stats.healthPercent}%"),
          MetricLine("المراكز الطبية", "312 مركزاً"),
          MetricLine("تغطية الطوارئ", "${(stats.healthPercent + 8).coerceAtMost(98)}%"),
        )
      CommandActionId.EDUCATION ->
        listOf(
          MetricLine("نسبة الالتحاق", "${stats.educationPercent}%"),
          MetricLine("المدارس المفتوحة", "11,400 مدرسة"),
          MetricLine("الجامعات الحكومية", "10 جامعات"),
        )
      CommandActionId.SERVICES ->
        listOf(
          MetricLine("كفاءة الخدمات", "${stats.servicesPercent}%"),
          MetricLine("الطرق الحيوية", "74% مفتوحة"),
          MetricLine("النظافة والبلديات", "مستقرة جزئياً"),
        )
      CommandActionId.FOREIGN_AFFAIRS ->
        listOf(
          MetricLine("مؤشر السلام الدولي", "${stats.peacePercent}%"),
          MetricLine("البعثات النشطة", "24 سفارة وبعثة"),
          MetricLine("الشهر الحالي", stats.monthLabel),
        )
      CommandActionId.JUSTICE ->
        listOf(
          MetricLine("انتظام المحاكم", "67%"),
          MetricLine("سيادة القانون", "${stats.stabilityPercent}%"),
          MetricLine("ملفات النزاهة", "قيد المراجعة"),
        )
      CommandActionId.SECURITY ->
        listOf(
          MetricLine("الأمن الوقائي", "${stats.securityPercent}%"),
          MetricLine("تأمين الممرات", "71%"),
          MetricLine("الاستخبارات", "جاهزية عالية"),
        )
      CommandActionId.PRESIDENTIAL_COUNCIL ->
        listOf(
          MetricLine("الشهر الرئاسي", stats.monthLabel),
          MetricLine("نسبة النجاح العام", "${stats.successRatePercent}%"),
          MetricLine("توافق المجلس", "${stats.stabilityPercent}%"),
        )
      CommandActionId.OIL ->
        listOf(
          MetricLine("الإنتاج الحالي", "${stats.oilProductionBarrelsK} ألف برميل/يوم"),
          MetricLine("الحقول الرئيسية", "مأرب • شبوة • حضرموت"),
          MetricLine("الشريك الحالي", stats.activeExplorationPlan),
        )
      CommandActionId.AGRICULTURE ->
        listOf(
          MetricLine("الاكتفاء الغذائي", "49%"),
          MetricLine("أبرز المحاصيل", "البن • الحبوب • الفواكه"),
          MetricLine("المناطق المنتجة", "إب • تعز • تهامة"),
        )
      CommandActionId.TRADE ->
        listOf(
          MetricLine("الحركة التجارية", "${stats.economyGrowthPercent}%"),
          MetricLine("المنافذ البحرية", "3 موانئ نشطة"),
          MetricLine("الميزان التجاري", "يتحسن تدريجياً"),
        )
      CommandActionId.TRANSPORT ->
        listOf(
          MetricLine("المطارات العاملة", "عدن • سيئون • الريان • صنعاء"),
          MetricLine("الممرات البرية", "68% سالكة"),
          MetricLine("أسطول النقل", "متوسط الكفاءة"),
        )
      CommandActionId.TELECOM ->
        listOf(
          MetricLine("تغطية الشبكة", "74%"),
          MetricLine("جودة الإنترنت", "متوسطة"),
          MetricLine("أمن البيانات", "${stats.securityPercent}%"),
        )
      CommandActionId.TOURISM ->
        listOf(
          MetricLine("المواقع التراثية", "صنعاء القديمة • سقطرى • شبام"),
          MetricLine("نسبة النشاط", "22%"),
          MetricLine("تعتمد على", "الأمن والسلام (${stats.peacePercent}%)"),
        )
      CommandActionId.SOCIAL_AFFAIRS ->
        listOf(
          MetricLine("الأسر المستفيدة", "1.4 مليون أسرة"),
          MetricLine("رضا الشعب", "${stats.satisfactionPercent}%"),
          MetricLine("شبكة الأمان", "نشطة"),
        )
      CommandActionId.ENDOWMENTS ->
        listOf(
          MetricLine("دعم المساجد والزكاة", "منتظم"),
          MetricLine("التماسك المجتمعي", "${stats.stabilityPercent}%"),
          MetricLine("المشاريع الخيرية", "48 مبادرة"),
        )
      CommandActionId.YOUTH ->
        listOf(
          MetricLine("نسبة الشباب", "62% من السكان"),
          MetricLine("فرص العمل", "تحتاج تحفيزاً"),
          MetricLine("المبادرات التقنية", "19 برنامجاً"),
        )
      CommandActionId.MEDIA ->
        listOf(
          MetricLine("تأثير الخطاب الوطني", "${stats.satisfactionPercent}%"),
          MetricLine("القنوات الرسمية", "مفعّلة"),
          MetricLine("الروح المعنوية", "مرتفعة"),
        )
      CommandActionId.ENVIRONMENT ->
        listOf(
          MetricLine("حماية السواحل وسقطرى", "أولوية قصوى"),
          MetricLine("جودة المياه", "${stats.waterPercent}%"),
          MetricLine("مكافحة التصحر", "3 برامج"),
        )
      CommandActionId.EXPATRIATES ->
        listOf(
          MetricLine("تحويلات المغتربين", "420 مليون / شهرياً"),
          MetricLine("تسهيل المعاملات", "نشط"),
          MetricLine("ثقة الاستثمار", "${stats.economyGrowthPercent}%"),
        )
      CommandActionId.TAKE_DECISION ->
        listOf(
          MetricLine("وضع اتخاذ القرار", "مفتوح للرئيس"),
          MetricLine("تقييم الذكاء الاصطناعي", "مفعّل"),
          MetricLine("نسبة النجاح الحالية", "${stats.successRatePercent}%"),
        )
      CommandActionId.NEGOTIATIONS ->
        listOf(
          MetricLine("مؤشر السلام", "${stats.peacePercent}%"),
          MetricLine("محاور للتفاوض", "$frontCitiesCount محاور"),
          MetricLine("فرصة التهدئة", "مرتفعة"),
        )
      CommandActionId.MILITARY_ORDERS ->
        listOf(
          MetricLine("الجاهزية", "${stats.militaryReadinessPercent}%"),
          MetricLine("القوات", "${stats.soldiersCount} جندي"),
          MetricLine("محاور خاضعة للدولة", "$stateCitiesCount / ${cities.size}"),
        )
      CommandActionId.PROJECTS ->
        listOf(
          MetricLine("المشروع الجاري", stats.activeProjectName),
          MetricLine("الحالة", if (stats.activeProjectStopped) "متوقف" else "قيد التنفيذ"),
          MetricLine("الخزينة", "${stats.treasuryMillions} مليون"),
        )
      CommandActionId.STOP_PROJECT ->
        listOf(
          MetricLine("المشروع المستهدف", stats.activeProjectName),
          MetricLine("الخسارة عند الإيقاف", "420 مليون"),
          MetricLine("الرصيد المتبقي بعدها", "${(stats.treasuryMillions - 420).coerceAtLeast(0)} مليون"),
        )
      CommandActionId.ALTERNATIVE_PLAN ->
        listOf(
          MetricLine("الوضع الحالي", stats.activeExplorationPlan),
          MetricLine("الخيارات المتاحة", "شركة محلية • شركة خليجية • تأجيل"),
          MetricLine("القطاع", "التنقيب عن النفط والغاز"),
        )
    }
  }

  fun getActionPresetsFor(id: CommandActionId): List<ActionPreset> =
    when (id) {
      CommandActionId.NEGOTIATIONS ->
        listOf(
          ActionPreset(
            id = "neg_truce",
            title = "إعلان مبادرة تهدئة وفتح الممرات",
            description = "يرفع مؤشر السلام ويحسّن رضا الشعب.",
            treasuryDelta = 120,
            peaceDelta = 10,
            militaryDelta = -2,
            stabilityDelta = 6,
            satisfactionDelta = 8,
            earnedDeltaM = 0.25,
            resultNote = "استجابت الأطراف لمبادرة التهدئة وارتفع مؤشر السلام بشكل ملحوظ.",
          ),
          ActionPreset(
            id = "neg_prisoners",
            title = "إتمام صفقة تبادل إنساني",
            description = "يعزز الثقة المتبادلة ويدعم الاستقرار.",
            treasuryDelta = -60,
            peaceDelta = 8,
            stabilityDelta = 5,
            satisfactionDelta = 10,
            spentDeltaM = 0.06,
            resultNote = "حققت الصفقة ارتياحاً شعبياً واسعاً ودفعت المفاوضات للأمام.",
          ),
        )
      CommandActionId.MILITARY_ORDERS ->
        listOf(
          ActionPreset(
            id = "mil_readiness",
            title = "رفع الجاهزية وتأمين المنشآت الحيوية",
            description = "يزيد الجاهزية العسكرية والأمن بتكلفة من الخزينة.",
            treasuryDelta = -180,
            peaceDelta = -4,
            militaryDelta = 9,
            stabilityDelta = 4,
            spentDeltaM = 0.18,
            resultNote = "انتشرت الوحدات لتأمين الحقول والموانئ وارتفعت الجاهزية القتالية.",
          ),
          ActionPreset(
            id = "mil_defense_line",
            title = "إعادة تموضع دفاعي متوازن",
            description = "يحافظ على القوة دون تصعيد.",
            treasuryDelta = -70,
            peaceDelta = 2,
            militaryDelta = 4,
            stabilityDelta = 3,
            spentDeltaM = 0.07,
            resultNote = "تحصّنت خطوط الدفاع بكفاءة وتراجعت الخروقات الميدانية.",
          ),
        )
      CommandActionId.PROJECTS ->
        listOf(
          ActionPreset(
            id = "proj_power",
            title = "تشغيل محطة طاقة شمسية وطنية",
            description = "يدعم الكهرباء ورضا المواطنين.",
            treasuryDelta = -220,
            stabilityDelta = 5,
            satisfactionDelta = 9,
            spentDeltaM = 0.22,
            earnedDeltaM = 0.35,
            resultNote = "بدأت المحطة بضخ الطاقة وتحسنت ساعات الكهرباء في المدن.",
          ),
          ActionPreset(
            id = "proj_port",
            title = "توسعة رصيف الميناء التجاري",
            description = "يزيد عوائد التجارة والخزينة.",
            treasuryDelta = 280,
            stabilityDelta = 4,
            satisfactionDelta = 4,
            spentDeltaM = 0.15,
            earnedDeltaM = 0.45,
            resultNote = "ارتفعت طاقة الاستيعاب في الميناء وتدفقت إيرادات جمركية جديدة.",
          ),
        )
      CommandActionId.ALTERNATIVE_PLAN ->
        listOf(
          ActionPreset(
            id = "alt_local",
            title = "شركة محلية",
            description = "إسناد التنقيب لكوادر وطنية وشركة محلية باستقلالية كاملة.",
            treasuryDelta = 180,
            peaceDelta = 4,
            stabilityDelta = 6,
            satisfactionDelta = 7,
            spentDeltaM = 0.14,
            earnedDeltaM = 0.32,
            resultNote = "تم توقيع العقد مع شركة محلية؛ تبقى العوائد داخل الوطن مع نمو متدرج.",
          ),
          ActionPreset(
            id = "alt_gulf",
            title = "شركة خليجية",
            description = "شراكة استراتيجية مع شركة خليجية بتمويل وتقنية سريعة.",
            treasuryDelta = 420,
            peaceDelta = 6,
            stabilityDelta = 5,
            satisfactionDelta = 5,
            spentDeltaM = 0.20,
            earnedDeltaM = 0.65,
            resultNote = "دخلت شركة خليجية للاستثمار الفوري ورفعت تدفقات الخزينة بسرعة.",
          ),
          ActionPreset(
            id = "alt_postpone",
            title = "تأجيل",
            description = "تجميد التنقيب مؤقتاً لحين استقرار الأوضاع وتوافر شروط أفضل.",
            treasuryDelta = -40,
            peaceDelta = 3,
            stabilityDelta = 1,
            satisfactionDelta = -2,
            lostDeltaM = 0.04,
            resultNote = "تم تأجيل التنقيب لتفادي المخاطر، مع خسارة تشغيلية طفيفة.",
          ),
        )
      else -> emptyList()
    }

  fun calculateStateBudget(
    stats: GovernanceStats,
    cities: List<YemenMapCity>,
  ): StateBudgetSummary {
    val totalRevenue = stats.monthlyIncomeMillions
    val totalExpense = stats.monthlyExpenseMillions
    val netSurplus = totalRevenue - totalExpense

    val controlledPorts =
      cities.count { it.controller == CityControlStatus.STATE && it.resourceType == MapResourceType.PORT }
    val portRevenue =
      (220 + controlledPorts * 110).coerceAtMost((totalRevenue * 0.45).toInt())
    val oilRevenue =
      (stats.oilProductionBarrelsK * 6.5).toInt().coerceIn(180, (totalRevenue * 0.50).toInt())
    val domesticRevenue =
      (totalRevenue - portRevenue - oilRevenue).coerceAtLeast(80)

    val defAlloc = (totalExpense * 0.30).toInt().coerceAtLeast(50)
    val elecAlloc = (totalExpense * 0.18).toInt().coerceAtLeast(30)
    val waterAlloc = (totalExpense * 0.14).toInt().coerceAtLeast(20)
    val healthAlloc = (totalExpense * 0.14).toInt().coerceAtLeast(20)
    val eduAlloc = (totalExpense * 0.14).toInt().coerceAtLeast(20)
    val servAlloc =
      (totalExpense - defAlloc - elecAlloc - waterAlloc - healthAlloc - eduAlloc).coerceAtLeast(20)

    val lines =
      listOf(
        MinistryBudgetLine(
          ministryId = CommandActionId.DEFENSE,
          ministryName = "وزارة الدفاع والأمن",
          categoryLabel = "القوات المسلحة والأمن الداخلي",
          allocatedMonthlyMillions = defAlloc,
          currentMetricPercent = stats.militaryReadinessPercent,
          metricLabel = "الجاهزية ${stats.militaryReadinessPercent}% • الأمن ${stats.securityPercent}%",
        ),
        MinistryBudgetLine(
          ministryId = CommandActionId.ELECTRICITY,
          ministryName = "وزارة الكهرباء والطاقة",
          categoryLabel = "محطات وتوليد وتوزيع الطاقة",
          allocatedMonthlyMillions = elecAlloc,
          currentMetricPercent = stats.electricityPercent,
          metricLabel = "تغطية الكهرباء ${stats.electricityPercent}%",
        ),
        MinistryBudgetLine(
          ministryId = CommandActionId.WATER,
          ministryName = "وزارة المياه والبيئة",
          categoryLabel = "شبكات الإمداد والسدود والتحلية",
          allocatedMonthlyMillions = waterAlloc,
          currentMetricPercent = stats.waterPercent,
          metricLabel = "تغطية المياه ${stats.waterPercent}%",
        ),
        MinistryBudgetLine(
          ministryId = CommandActionId.HEALTH,
          ministryName = "وزارة الصحة العامة",
          categoryLabel = "المستشفيات والطوارئ والمستلزمات",
          allocatedMonthlyMillions = healthAlloc,
          currentMetricPercent = stats.healthPercent,
          metricLabel = "الجاهزية الطبية ${stats.healthPercent}%",
        ),
        MinistryBudgetLine(
          ministryId = CommandActionId.EDUCATION,
          ministryName = "وزارة التربية والتعليم",
          categoryLabel = "المدارس والجامعات والتعليم الفني",
          allocatedMonthlyMillions = eduAlloc,
          currentMetricPercent = stats.educationPercent,
          metricLabel = "مستوى التعليم والالتحاق ${stats.educationPercent}%",
        ),
        MinistryBudgetLine(
          ministryId = CommandActionId.SERVICES,
          ministryName = "وزارة الخدمات والبلديات",
          categoryLabel = "صيانة الطرق والجسور والنظافة العامة",
          allocatedMonthlyMillions = servAlloc,
          currentMetricPercent = stats.servicesPercent,
          metricLabel = "كفاءة الخدمات العامة ${stats.servicesPercent}%",
        ),
      )

    return StateBudgetSummary(
      totalMonthlyRevenueMillions = totalRevenue,
      totalMonthlyExpenseMillions = totalExpense,
      netMonthlySurplusMillions = netSurplus,
      treasuryBalanceMillions = stats.treasuryMillions,
      oilRevenuesMillions = oilRevenue,
      tradeAndPortsRevenuesMillions = portRevenue,
      domesticRevenuesMillions = domesticRevenue,
      ministryLines = lines,
    )
  }
}
