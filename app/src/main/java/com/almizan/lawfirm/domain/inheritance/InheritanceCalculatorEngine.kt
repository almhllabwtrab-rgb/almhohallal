package com.almizan.lawfirm.domain.inheritance

import kotlin.math.abs

object InheritanceCalculatorEngine {

    private data class MutableShare(
        val name: String,
        val count: Int,
        var shareType: String,
        var numerator: Double,
        var denominator: Double,
        var legalBasis: String,
        val isSpouse: Boolean = false,
        var isAsaba: Boolean = false,
        var asabaWeight: Int = 0
    ) {
        fun ratio(): Double = if (denominator == 0.0) 0.0 else numerator / denominator
    }

    fun calculate(input: HeirsInput): InheritanceCalculationResult {
        val validWill = input.willAmount.coerceAtMost((input.estateAmount - input.debtsAndFuneral).coerceAtLeast(0.0) / 3.0)
        val totalDeductions = (input.debtsAndFuneral + validWill).coerceAtMost(input.estateAmount)
        val netEstate = (input.estateAmount - totalDeductions).coerceAtLeast(0.0)

        val activeShares = mutableListOf<MutableShare>()
        val blockedList = mutableListOf<HeirShareResult>()

        val hasMaleDescendant = input.sonsCount > 0 || input.grandsonsCount > 0
        val hasAnyDescendant = hasMaleDescendant || input.daughtersCount > 0 || input.granddaughtersCount > 0
        val hasMaleAscendant = input.hasFather || input.hasPaternalGrandfather
        val totalSiblings = input.fullBrothersCount + input.fullSistersCount +
                input.paternalBrothersCount + input.paternalSistersCount + input.maternalSiblingsCount

        if (input.hasSpouse) {
            if (input.deceasedGender == DeceasedGender.FEMALE) {
                if (hasAnyDescendant) {
                    activeShares.add(
                        MutableShare("الزوج", 1, "فرض (الربع)", 1.0, 4.0,
                            "يرث الزوج الربع فرضاً لوجود الفرع الوارث", isSpouse = true)
                    )
                } else {
                    activeShares.add(
                        MutableShare("الزوج", 1, "فرض (النصف)", 1.0, 2.0,
                            "يرث الزوج النصف فرضاً لعدم وجود فرع وارث", isSpouse = true)
                    )
                }
            } else {
                val wives = input.wivesCount.coerceIn(1, 4)
                val title = if (wives == 1) "الزوجة" else "الزوجات ($wives)"
                if (hasAnyDescendant) {
                    activeShares.add(
                        MutableShare(title, wives, "فرض (الثمن)", 1.0, 8.0,
                            "ترث الزوجة الثمن فرضاً لوجود الفرع الوارث (يشتركن فيه عند التعدد)", isSpouse = true)
                    )
                } else {
                    activeShares.add(
                        MutableShare(title, wives, "فرض (الربع)", 1.0, 4.0,
                            "ترث الزوجة الربع فرضاً لعدم وجود فرع وارث (يشتركن فيه عند التعدد)", isSpouse = true)
                    )
                }
            }
        }

        if (input.hasFather) {
            when {
                hasMaleDescendant -> {
                    activeShares.add(
                        MutableShare("الأب", 1, "فرض (السدس)", 1.0, 6.0,
                            "يرث الأب السدس فرضاً لوجود الفرع الوارث المذكر")
                    )
                }
                hasAnyDescendant -> {
                    activeShares.add(
                        MutableShare("الأب", 1, "فرض وتعصيب (السدس + الباقي)", 1.0, 6.0,
                            "يرث الأب السدس فرضاً والباقي تعصيباً لوجود الفرع الوارث المؤنث فقط",
                            isAsaba = true, asabaWeight = 1)
                    )
                }
                else -> {
                    activeShares.add(
                        MutableShare("الأب", 1, "تعصيب بالنفس", 0.0, 1.0,
                            "يرث الأب جميع الباقي تعصيباً لعدم وجود فرع وارث",
                            isAsaba = true, asabaWeight = 1)
                    )
                }
            }
            if (input.hasPaternalGrandfather) {
                blockedList.add(
                    HeirShareResult("الجد الصحيح (أب الأب)", 1, "محجوب", "0", 0.0, 0.0, 0.0,
                        "محجوب حجب حرمان بالأب الأقرب منه درجة")
                )
            }
        } else if (input.hasPaternalGrandfather) {
            when {
                hasMaleDescendant -> {
                    activeShares.add(
                        MutableShare("الجد الصحيح", 1, "فرض (السدس)", 1.0, 6.0,
                            "يقوم الجد مقام الأب عند فقده ويرث السدس لوجود الفرع المذكر")
                    )
                }
                hasAnyDescendant -> {
                    activeShares.add(
                        MutableShare("الجد الصحيح", 1, "فرض وتعصيب", 1.0, 6.0,
                            "يرث الجد السدس فرضاً والباقي تعصيباً لوجود الفرع المؤنث",
                            isAsaba = true, asabaWeight = 1)
                    )
                }
                else -> {
                    activeShares.add(
                        MutableShare("الجد الصحيح", 1, "تعصيب بالنفس", 0.0, 1.0,
                            "يرث الجد الباقي تعصيباً لعدم وجود الأب والفرع الوارث",
                            isAsaba = true, asabaWeight = 1)
                    )
                }
            }
        }

        val isUmariyyah = !hasAnyDescendant && totalSiblings < 2 && input.hasSpouse && input.hasFather && input.hasMother
        if (input.hasMother) {
            when {
                hasAnyDescendant || totalSiblings >= 2 -> {
                    activeShares.add(
                        MutableShare("الأم", 1, "فرض (السدس)", 1.0, 6.0,
                            "ترث الأم السدس فرضاً لوجود فرع وارث أو جمع من الإخوة (اثنان فأكثر)")
                    )
                }
                isUmariyyah -> {
                    val spouseRatio = if (input.deceasedGender == DeceasedGender.FEMALE) 0.5 else 0.25
                    val remAfterSpouse = 1.0 - spouseRatio
                    val motherRatio = remAfterSpouse / 3.0
                    activeShares.add(
                        MutableShare("الأم", 1, "ثلث الباقي (المسألة العمرية)", motherRatio, 1.0,
                            "ترث الأم ثلث الباقي بعد فرض أحد الزوجين في إحدى المسألتين العمريتين")
                    )
                }
                else -> {
                    activeShares.add(
                        MutableShare("الأم", 1, "فرض (الثلث)", 1.0, 3.0,
                            "ترث الأم الثلث فرضاً لعدم وجود فرع وارث أو جمع من الإخوة")
                    )
                }
            }
            if (input.hasMaternalGrandmother) {
                blockedList.add(HeirShareResult("الجدة لأم", 1, "محجوبة", "0", 0.0, 0.0, 0.0, "محجوبة بالأم"))
            }
            if (input.hasPaternalGrandmother) {
                blockedList.add(HeirShareResult("الجدة لأب", 1, "محجوبة", "0", 0.0, 0.0, 0.0, "محجوبة بالأم"))
            }
        } else {
            val grandmothers = mutableListOf<String>()
            if (input.hasMaternalGrandmother) grandmothers.add("الجدة لأم")
            if (input.hasPaternalGrandmother) {
                if (input.hasFather) {
                    blockedList.add(HeirShareResult("الجدة لأب", 1, "محجوبة", "0", 0.0, 0.0, 0.0, "محجوبة بالأب لأنها تدلي به"))
                } else {
                    grandmothers.add("الجدة لأب")
                }
            }
            if (grandmothers.isNotEmpty()) {
                activeShares.add(
                    MutableShare(
                        grandmothers.joinToString(" و "), grandmothers.size,
                        "فرض (السدس)", 1.0, 6.0,
                        "ترث الجدة الصحيحة السدس فرضاً عند عدم وجود الأم (ويشتركن فيه عند التعدد)"
                    )
                )
            }
        }

        if (input.sonsCount > 0) {
            activeShares.add(
                MutableShare("الأبناء", input.sonsCount, "تعصيب بالنفس", 0.0, 1.0,
                    "يرث الأبناء الباقي تعصيباً (للذكر مثل حظ الأنثيين إن وجدت بنات)",
                    isAsaba = true, asabaWeight = input.sonsCount * 2)
            )
            if (input.daughtersCount > 0) {
                activeShares.add(
                    MutableShare("البنات", input.daughtersCount, "تعصيب بالغير", 0.0, 1.0,
                        "ترث البنات بالتعصيب مع الأبناء للذكر مثل حظ الأنثيين",
                        isAsaba = true, asabaWeight = input.daughtersCount)
                )
            }
            if (input.grandsonsCount > 0) {
                blockedList.add(HeirShareResult("أبناء الابن", input.grandsonsCount, "محجوبون", "0", 0.0, 0.0, 0.0, "محجوبون بالابن المباشر"))
            }
            if (input.granddaughtersCount > 0) {
                blockedList.add(HeirShareResult("بنات الابن", input.granddaughtersCount, "محجوبات", "0", 0.0, 0.0, 0.0, "محجوبات بالابن المباشر"))
            }
        } else {
            if (input.daughtersCount == 1) {
                activeShares.add(
                    MutableShare("البنت", 1, "فرض (النصف)", 1.0, 2.0,
                        "ترث البنت الواحدة النصف فرضاً لانفرادها وعدم وجود معصب")
                )
            } else if (input.daughtersCount >= 2) {
                activeShares.add(
                    MutableShare("البنات", input.daughtersCount, "فرض (الثلثان)", 2.0, 3.0,
                        "ترث البنات الثلثين فرضاً لتعددهن وعدم وجود معصب")
                )
            }

            if (input.grandsonsCount > 0) {
                activeShares.add(
                    MutableShare("أبناء الابن", input.grandsonsCount, "تعصيب بالنفس", 0.0, 1.0,
                        "يرث أبناء الابن الباقي تعصيباً لعدم وجود ابن صلب",
                        isAsaba = true, asabaWeight = input.grandsonsCount * 2)
                )
                if (input.granddaughtersCount > 0) {
                    activeShares.add(
                        MutableShare("بنات الابن", input.granddaughtersCount, "تعصيب بالغير", 0.0, 1.0,
                            "يعصبن بأبناء الابن للذكر مثل حظ الأنثيين",
                            isAsaba = true, asabaWeight = input.granddaughtersCount)
                    )
                }
            } else if (input.granddaughtersCount > 0) {
                when (input.daughtersCount) {
                    0 -> {
                        if (input.granddaughtersCount == 1) {
                            activeShares.add(
                                MutableShare("بنت الابن", 1, "فرض (النصف)", 1.0, 2.0,
                                    "ترث بنت الابن النصف فرضاً لانفرادها وعدم وجود فرع أعلى")
                            )
                        } else {
                            activeShares.add(
                                MutableShare("بنات الابن", input.granddaughtersCount, "فرض (الثلثان)", 2.0, 3.0,
                                    "ترث بنات الابن الثلثين لتعددهن وعدم وجود فرع أعلى")
                            )
                        }
                    }
                    1 -> {
                        activeShares.add(
                            MutableShare("بنات الابن", input.granddaughtersCount, "فرض (السدس تكملة للثلثين)", 1.0, 6.0,
                                "ترث بنت الابن السدس تكملة للثلثين مع البنت الصلبية صاحبة النصف")
                        )
                    }
                    else -> {
                        blockedList.add(
                            HeirShareResult("بنات الابن", input.granddaughtersCount, "محجوبات", "0", 0.0, 0.0, 0.0,
                                "سقطن لاستغراق البنات الصلبيات فرض الثلثين وعدم وجود ابن ابن يعصبهن")
                        )
                    }
                }
            }
        }

        if (input.maternalSiblingsCount > 0) {
            if (hasAnyDescendant || hasMaleAscendant) {
                blockedList.add(
                    HeirShareResult("الإخوة/الأخوات لأم", input.maternalSiblingsCount, "محجوبون", "0", 0.0, 0.0, 0.0,
                        "محجوبون بالفرع الوارث أو بالأصل الوارث المذكر (الأب أو الجد)")
                )
            } else if (input.maternalSiblingsCount == 1) {
                activeShares.add(
                    MutableShare("أخ/أخت لأم", 1, "فرض (السدس)", 1.0, 6.0,
                        "يرث الواحد من ولد الأم السدس فرضاً في الكلالة")
                )
            } else {
                activeShares.add(
                    MutableShare("الإخوة والأخوات لأم", input.maternalSiblingsCount, "فرض (الثلث بالتساوي)", 1.0, 3.0,
                        "يرث جمع ولد الأم الثلث فرضاً يقسم بينهم بالتساوي ذكرهم وأنثاهم سواء")
                )
            }
        }

        val brothersBlocked = hasMaleDescendant || hasMaleAscendant
        if (brothersBlocked) {
            if (input.fullBrothersCount > 0) {
                blockedList.add(HeirShareResult("الإخوة الأشقاء", input.fullBrothersCount, "محجوبون", "0", 0.0, 0.0, 0.0, "محجوبون بالفرع الوارث المذكر أو بالأب/الجد"))
            }
            if (input.fullSistersCount > 0) {
                blockedList.add(HeirShareResult("الأخوات الشقيقات", input.fullSistersCount, "محجوبات", "0", 0.0, 0.0, 0.0, "محجوبات بالفرع الوارث المذكر أو بالأب/الجد"))
            }
            if (input.paternalBrothersCount > 0) {
                blockedList.add(HeirShareResult("الإخوة لأب", input.paternalBrothersCount, "محجوبون", "0", 0.0, 0.0, 0.0, "محجوبون بالفرع الوارث المذكر أو بالأب/الجد"))
            }
            if (input.paternalSistersCount > 0) {
                blockedList.add(HeirShareResult("الأخوات لأب", input.paternalSistersCount, "محجوبات", "0", 0.0, 0.0, 0.0, "محجوبات بالفرع الوارث المذكر أو بالأب/الجد"))
            }
        } else {
            val hasFemaleDescendantOnly = hasAnyDescendant && !hasMaleDescendant
            if (input.fullBrothersCount > 0) {
                activeShares.add(
                    MutableShare("الإخوة الأشقاء", input.fullBrothersCount, "تعصيب بالنفس", 0.0, 1.0,
                        "يرث الإخوة الأشقاء الباقي تعصيباً",
                        isAsaba = true, asabaWeight = input.fullBrothersCount * 2)
                )
                if (input.fullSistersCount > 0) {
                    activeShares.add(
                        MutableShare("الأخوات الشقيقات", input.fullSistersCount, "تعصيب بالغير", 0.0, 1.0,
                            "تعصب الأخوات الشقيقات بالإخوة الأشقاء للذكر مثل حظ الأنثيين",
                            isAsaba = true, asabaWeight = input.fullSistersCount)
                    )
                }
                if (input.paternalBrothersCount > 0) {
                    blockedList.add(HeirShareResult("الإخوة لأب", input.paternalBrothersCount, "محجوبون", "0", 0.0, 0.0, 0.0, "محجوبون بالأخ الشقيق"))
                }
                if (input.paternalSistersCount > 0) {
                    blockedList.add(HeirShareResult("الأخوات لأب", input.paternalSistersCount, "محجوبات", "0", 0.0, 0.0, 0.0, "محجوبات بالأخ الشقيق"))
                }
            } else {
                if (input.fullSistersCount > 0) {
                    if (hasFemaleDescendantOnly) {
                        activeShares.add(
                            MutableShare("الأخوات الشقيقات", input.fullSistersCount, "تعصيب مع الغير", 0.0, 1.0,
                                "تصير الأخوات الشقيقات عصبة مع البنات أو بنات الابن ويأخذن الباقي",
                                isAsaba = true, asabaWeight = input.fullSistersCount)
                        )
                        if (input.paternalBrothersCount > 0) {
                            blockedList.add(HeirShareResult("الإخوة لأب", input.paternalBrothersCount, "محجوبون", "0", 0.0, 0.0, 0.0, "محجوبون بالأخت الشقيقة العاصبة مع الغير"))
                        }
                        if (input.paternalSistersCount > 0) {
                            blockedList.add(HeirShareResult("الأخوات لأب", input.paternalSistersCount, "محجوبات", "0", 0.0, 0.0, 0.0, "محجوبات بالأخت الشقيقة العاصبة مع الغير"))
                        }
                    } else {
                        if (input.fullSistersCount == 1) {
                            activeShares.add(
                                MutableShare("الأخت الشقيقة", 1, "فرض (النصف)", 1.0, 2.0,
                                    "ترث الأخت الشقيقة الواحدة النصف فرضاً")
                            )
                        } else {
                            activeShares.add(
                                MutableShare("الأخوات الشقيقات", input.fullSistersCount, "فرض (الثلثان)", 2.0, 3.0,
                                    "ترث الأخوات الشقيقات الثلثين فرضاً لتعددهن")
                            )
                        }
                        handlePaternalSiblings(input, activeShares, blockedList, false)
                    }
                } else {
                    handlePaternalSiblings(input, activeShares, blockedList, hasFemaleDescendantOnly)
                }
            }
        }

        val fixedSum = activeShares.sumOf { it.ratio() }
        val asabaList = activeShares.filter { it.isAsaba }
        val totalAsabaWeight = asabaList.sumOf { it.asabaWeight }

        var caseStatus = "عادلة (استغرقت الفروض أو الباقي للعصبة)"
        val finalRatios = mutableMapOf<MutableShare, Double>()

        if (fixedSum > 1.00001) {
            caseStatus = "مسألة عائلة (العول) — زادت الفروض عن الواحد الصحيح فدخل النقص على الجميع بنسبة فروضهم"
            for (s in activeShares) {
                finalRatios[s] = s.ratio() / fixedSum
            }
        } else {
            val remainder = (1.0 - fixedSum).coerceAtLeast(0.0)
            if (remainder > 0.00001 && totalAsabaWeight > 0) {
                for (s in activeShares) {
                    val base = s.ratio()
                    val asabaPart = if (s.isAsaba) remainder * (s.asabaWeight.toDouble() / totalAsabaWeight) else 0.0
                    finalRatios[s] = base + asabaPart
                }
                caseStatus = if (fixedSum == 0.0) "تعصيب محض" else "أصحاب فروض وعصبة"
            } else if (remainder > 0.00001 && totalAsabaWeight == 0) {
                val nonSpouseShares = activeShares.filter { !it.isSpouse }
                val nonSpouseSum = nonSpouseShares.sumOf { it.ratio() }
                if (nonSpouseSum > 0.0) {
                    caseStatus = "مسألة ردية (الرد) — رُدّ الفائض على أصحاب الفروض النسبية عدا الزوجين"
                    for (s in activeShares) {
                        if (s.isSpouse) {
                            finalRatios[s] = s.ratio()
                        } else {
                            finalRatios[s] = s.ratio() + remainder * (s.ratio() / nonSpouseSum)
                        }
                    }
                } else {
                    for (s in activeShares) {
                        finalRatios[s] = s.ratio()
                    }
                    caseStatus = "فرض أحد الزوجين فقط (الباقي لبيت المال أو ذوي الأرحام)"
                }
            } else {
                for (s in activeShares) {
                    finalRatios[s] = s.ratio()
                }
            }
        }

        val results = activeShares.map { s ->
            val r = finalRatios[s] ?: 0.0
            val amount = netEstate * r
            val perPerson = if (s.count > 0) amount / s.count else 0.0
            val fractionDisplay = formatFractionDisplay(s, r, fixedSum > 1.00001)
            HeirShareResult(
                heirName = s.name,
                count = s.count,
                shareType = s.shareType,
                fractionText = fractionDisplay,
                percentage = r * 100.0,
                totalAmount = amount,
                perPersonAmount = perPerson,
                legalBasis = s.legalBasis
            )
        }

        val baseDenom = computeLCMDenominator(activeShares)
        val finalDenom = if (fixedSum > 1.00001) kotlin.math.round(baseDenom * fixedSum).toInt() else baseDenom

        return InheritanceCalculationResult(
            grossEstate = input.estateAmount,
            deductions = totalDeductions,
            netEstate = netEstate,
            baseDenominator = baseDenom,
            finalDenominator = finalDenom,
            caseStatus = caseStatus,
            shares = results,
            blockedHeirs = blockedList
        )
    }

    private fun handlePaternalSiblings(
        input: HeirsInput,
        activeShares: MutableList<MutableShare>,
        blockedList: MutableList<HeirShareResult>,
        hasFemaleDescendantOnly: Boolean
    ) {
        if (input.paternalBrothersCount > 0) {
            activeShares.add(
                MutableShare("الإخوة لأب", input.paternalBrothersCount, "تعصيب بالنفس", 0.0, 1.0,
                    "يرث الإخوة لأب الباقي تعصيباً عند عدم وجود الأشقاء",
                    isAsaba = true, asabaWeight = input.paternalBrothersCount * 2)
            )
            if (input.paternalSistersCount > 0) {
                activeShares.add(
                    MutableShare("الأخوات لأب", input.paternalSistersCount, "تعصيب بالغير", 0.0, 1.0,
                        "يعصبن بالإخوة لأب للذكر مثل حظ الأنثيين",
                        isAsaba = true, asabaWeight = input.paternalSistersCount)
                )
            }
        } else if (input.paternalSistersCount > 0) {
            if (hasFemaleDescendantOnly) {
                activeShares.add(
                    MutableShare("الأخوات لأب", input.paternalSistersCount, "تعصيب مع الغير", 0.0, 1.0,
                        "تصير الأخوات لأب عصبة مع البنات عند عدم وجود الأشقاء",
                        isAsaba = true, asabaWeight = input.paternalSistersCount)
                )
            } else {
                when (input.fullSistersCount) {
                    0 -> {
                        if (input.paternalSistersCount == 1) {
                            activeShares.add(
                                MutableShare("الأخت لأب", 1, "فرض (النصف)", 1.0, 2.0,
                                    "ترث الأخت لأب النصف فرضاً لانفرادها وعدم وجود شقيق أو شقيقة")
                            )
                        } else {
                            activeShares.add(
                                MutableShare("الأخوات لأب", input.paternalSistersCount, "فرض (الثلثان)", 2.0, 3.0,
                                    "ترث الأخوات لأب الثلثين لتعددهن وعدم وجود الأشقاء")
                            )
                        }
                    }
                    1 -> {
                        activeShares.add(
                            MutableShare("الأخوات لأب", input.paternalSistersCount, "فرض (السدس تكملة للثلثين)", 1.0, 6.0,
                                "ترث الأخت لأب السدس تكملة للثلثين مع الأخت الشقيقة صاحبة النصف")
                        )
                    }
                    else -> {
                        blockedList.add(
                            HeirShareResult("الأخوات لأب", input.paternalSistersCount, "محجوبات", "0", 0.0, 0.0, 0.0,
                                "سقطن لاستغراق الأخوات الشقيقات فرض الثلثين وعدم وجود أخ لأب يعصبهن")
                        )
                    }
                }
            }
        }
    }

    private fun formatFractionDisplay(s: MutableShare, finalRatio: Double, isAwl: Boolean): String {
        if (s.numerator == 0.0 && s.isAsaba) return "الباقي تعصيباً"
        if (s.numerator > 0.0 && s.isAsaba) return "${s.numerator.toInt()}/${s.denominator.toInt()} + الباقي"
        if (s.denominator == 1.0) return String.format("%.2f%%", finalRatio * 100)
        val base = "${s.numerator.toInt()}/${s.denominator.toInt()}"
        return if (isAwl) "$base (عالت)" else base
    }

    private fun computeLCMDenominator(shares: List<MutableShare>): Int {
        val denoms = shares.map { it.denominator.toInt() }.filter { it > 1 }.distinct()
        if (denoms.isEmpty()) return 1
        return denoms.fold(1) { acc, d -> lcm(acc, d) }
    }

    private fun gcd(a: Int, b: Int): Int = if (b == 0) a else gcd(b, a % b)
    private fun lcm(a: Int, b: Int): Int = abs(a * b) / gcd(a, b)
}
