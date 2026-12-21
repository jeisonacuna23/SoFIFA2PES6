package com.sofifa2pes6

import kotlin.math.roundToInt

data class ConversionResult(
    val name: String,
    val fileName: String,
    val output: String
)

object SoFIFAConverter {

    private fun clamp(value: Double, min: Int, max: Int): Int =
        value.roundToInt().coerceIn(min, max)

    private fun getStat(raw: String, pattern: String, fallback: Int): Int {
        val labels = pattern
            .replace("(\\d{2})\\s+", "")
            .split("|")
            .map { it.trim() }

        val lines = raw.lines()

        for (label in labels) {
            for (i in lines.indices) {
                if (lines[i].trim().equals(label, ignoreCase = true)) {
                    val inline = Regex(
                        "^${Regex.escape(label)}\\s+(\\d{1,2})$",
                        RegexOption.IGNORE_CASE
                    ).find(lines[i])

                    if (inline != null) {
                        return inline.groupValues[1].toInt()
                    }

                    for (j in i + 1 until minOf(i + 4, lines.size)) {
                        val candidate = lines[j].trim()
                        if (candidate.isEmpty()) continue

                        if (candidate.matches(Regex("\\d{1,2}"))) {
                            return candidate.toInt()
                        }
                        break
                    }
                }
            }
        }

        val match = Regex(pattern, RegexOption.IGNORE_CASE).find(raw)
        return match?.groupValues?.get(1)?.toIntOrNull() ?: fallback
    }

    private fun mapPos(pos: String): String? {
        return when (pos.uppercase().trim()) {
            "GK" -> "GK"
            "CB" -> "CB"
            "LB", "RB" -> "SB"
            "LWB", "RWB" -> "WB"
            "CDM" -> "DMF"
            "CM" -> "CMF"
            "LM", "RM" -> "SMF"
            "CAM" -> "AMF"
            "LW", "RW" -> "WF"
            "CF" -> "SS"
            "ST" -> "CF"
            else -> null
        }
    }

    fun convert(raw: String): ConversionResult {
        val lines = raw.split(Regex("\\r?\\n"))
        var name = "Unknown Player"

        val overallIndex = lines.indexOfFirst {
            Regex("\\bOverall rating\\b", RegexOption.IGNORE_CASE)
                .containsMatchIn(it)
        }

        if (overallIndex > 0) {
            name = lines.subList(0, overallIndex)
                .lastOrNull { it.isNotBlank() }
                ?.trim()
                ?.replace(Regex("\\s*\\(\\d+\\)\\s*$"), "")
                ?: "Unknown Player"
        }

        val fileName = name.lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .ifEmpty { "jugador_pes6" }

        val footIndex = lines.indexOfFirst {
            it.trim().equals("Preferred foot", ignoreCase = true)
        }

        val foot = if (footIndex >= 0) {
            lines.drop(footIndex + 1)
                .firstOrNull { it.isNotBlank() }
                ?.trim()
        } else {
            Regex("Preferred Foot\\s*(Left|Right)", RegexOption.IGNORE_CASE)
                .find(raw)?.groupValues?.get(1)
        }

        val strongFoot = when (foot?.lowercase()) {
            "left" -> "L"
            else -> "R"
        }

        val wfMatch = Regex(
            "Weak Foot\\s*(\\d)|(\\d)\\s*★\\s*Weak Foot",
            RegexOption.IGNORE_CASE
        ).find(raw)

        val wfStars = (wfMatch?.groupValues?.get(1)?.takeIf { it.isNotEmpty() }
            ?: wfMatch?.groupValues?.get(2))?.toIntOrNull() ?: 3

        val weakFootFreq = mapOf(1 to 2, 2 to 4, 3 to 5, 4 to 7, 5 to 8)[wfStars] ?: 5
        val weakFootAcc = clamp(weakFootFreq.toDouble(), 1, 8)

        val positions = Regex(
            "\\b(GK|CB|LB|RB|LWB|RWB|CDM|CM|LM|RM|CAM|LW|RW|CF|ST)\\b",
            RegexOption.IGNORE_CASE
        ).findAll(raw)

        val posFound = mutableListOf<String>()
        for (match in positions) {
            val mapped = mapPos(match.value)
            if (mapped != null && mapped !in posFound) posFound.add(mapped)
            if (posFound.size >= 4) break
        }

        if (posFound.isEmpty()) posFound.add("CMF")

        val mainPos = posFound.first()
        val secPos = posFound.drop(1).joinToString(", ").ifEmpty { "Ninguna" }

        val crossing = getStat(raw, "(\\d{2})\\s+Crossing", 60)
        val finishing = getStat(raw, "(\\d{2})\\s+Finishing", 60)
        val heading = getStat(raw, "(\\d{2})\\s+Heading accuracy", 60)
        val shortPass = getStat(raw, "(\\d{2})\\s+Short passing", 65)
        val volleys = getStat(raw, "(\\d{2})\\s+Volleys", 60)
        val dribbling = getStat(raw, "(\\d{2})\\s+Dribbling", 65)
        val curve = getStat(raw, "(\\d{2})\\s+Curve", 60)
        val fkAcc = getStat(raw, "(\\d{2})\\s+FK Accuracy", 60)
        val longPass = getStat(raw, "(\\d{2})\\s+Long passing", 65)
        val ballControl = getStat(raw, "(\\d{2})\\s+Ball control", 65)
        val accel = getStat(raw, "(\\d{2})\\s+Acceleration", 68)
        val sprint = getStat(raw, "(\\d{2})\\s+Sprint speed", 68)
        val agility = getStat(raw, "(\\d{2})\\s+Agility", 68)
        val reactions = getStat(raw, "(\\d{2})\\s+Reactions", 65)
        val balance = getStat(raw, "(\\d{2})\\s+Balance", 65)
        val shotPower = getStat(raw, "(\\d{2})\\s+Shot power", 68)
        val jumping = getStat(raw, "(\\d{2})\\s+Jumping", 65)
        val stamina = getStat(raw, "(\\d{2})\\s+Stamina", 68)
        val strength = getStat(raw, "(\\d{2})\\s+Strength", 65)
        val longShots = getStat(raw, "(\\d{2})\\s+Long shots", 60)
        val aggression = getStat(raw, "(\\d{2})\\s+Aggression", 65)
        val interceptions = getStat(raw, "(\\d{2})\\s+Interceptions", 55)
        val positioning = getStat(raw, "(\\d{2})\\s+Attack position|Positioning", 65)
        val vision = getStat(raw, "(\\d{2})\\s+Vision", 65)
        val penalties = getStat(raw, "(\\d{2})\\s+Penalties", 60)
        val composure = getStat(raw, "(\\d{2})\\s+Composure", 65)
        val defAware = getStat(raw, "(\\d{2})\\s+Defensive awareness|Marking", 55)
        val standTackle = getStat(raw, "(\\d{2})\\s+Standing tackle", 55)
        val slideTackle = getStat(raw, "(\\d{2})\\s+Sliding tackle", 55)
        val gkDiving = getStat(raw, "(\\d{2})\\s+GK Diving", 50)
        val gkHandling = getStat(raw, "(\\d{2})\\s+GK Handling", 50)
        val gkReflexes = getStat(raw, "(\\d{2})\\s+GK Reflexes", 50)

        val pAttack = clamp((positioning * 0.6 + finishing * 0.25 + reactions * 0.15) * 1.02, 40, 99)
        val pDefence = clamp((defAware * 0.4 + standTackle * 0.35 + interceptions * 0.25) * 1.03, 35, 99)
        val pBalance = clamp(strength * 0.65 + balance * 0.35, 45, 99)
        val pStamina = clamp(stamina * 1.02, 45, 99)
        val pTopSpeed = clamp(sprint * 1.02, 50, 99)
        val pAccel = clamp(accel * 1.02, 50, 99)
        val pResponse = clamp(reactions * 1.03, 50, 99)
        val pAgility = clamp(agility * 1.02, 50, 99)
        val pDribAcc = clamp(dribbling * 0.6 + ballControl * 0.4, 45, 99)
        val pDribSpd = clamp(dribbling * 0.5 + sprint * 0.5, 45, 99)
        val pSPAcc = clamp(shortPass * 0.7 + vision * 0.3, 45, 99)
        val pSPSpd = clamp(shortPass * 0.5 + shotPower * 0.5, 45, 99)
        val pLPAcc = clamp(longPass * 0.55 + crossing * 0.45, 45, 99)
        val pLPSpd = clamp(longPass * 0.4 + shotPower * 0.6, 45, 99)
        val pShotAcc = clamp(finishing * 0.7 + longShots * 0.3, 40, 99)
        val pShotPow = clamp(shotPower * 1.03, 45, 99)
        val pShotTech = clamp(volleys * 0.55 + ballControl * 0.45, 40, 99)
        val pFKAcc = clamp(fkAcc.toDouble(), 40, 99)
        val pSwerve = clamp(curve.toDouble(), 40, 99)
        val pHeader = clamp(heading * 1.02, 40, 99)
        val pJump = clamp(jumping * 1.02, 45, 99)
        val pTech = clamp(ballControl * 0.65 + dribbling * 0.35, 45, 99)
        val pAgg = clamp(aggression * 1.02, 45, 99)
        val pMentality = clamp(composure * 0.6 + penalties * 0.4, 45, 99)
        val pGK = if (mainPos == "GK")
            clamp((gkDiving + gkHandling + gkReflexes) / 3.0 * 1.05, 50, 99)
        else 50
        val pTeam = clamp(vision * 0.5 + shortPass * 0.5, 45, 99)

        val specials = mutableListOf<String>()
        if (pDribAcc >= 86) specials.add("Dribbling*")
        if (pDribAcc >= 84 && pTopSpeed >= 84) specials.add("Tactical Dribble*")
        if (pAttack >= 84 && pResponse >= 82) specials.add("Positioning*")
        if (pAttack >= 85 && pShotAcc >= 82) specials.add("Scoring*")
        if (pSPAcc >= 85 && pTeam >= 82) specials.add("Playmaking*")
        if (pLPAcc >= 85) specials.add("Passing*")
        if (pShotPow >= 85) specials.add("Middle Shooting*")
        if (pLPAcc >= 83 && crossing >= 82) specials.add("Side*")
        if (pDefence >= 83 && standTackle >= 82) specials.add("Marking*")
        if (slideTackle >= 82) specials.add("Sliding Tackle*")
        if (pTeam >= 83 && pDefence >= 80) specials.add("Covering*")
        if (penalties >= 84) specials.add("Penalties*")
        if (pSwerve >= 85) specials.add("1-Touch Pass*")

        val output = buildString {
            appendLine("Name: $name")
            appendLine("Registered Position: $mainPos")
            appendLine("Secondary Positions: $secPos")
            appendLine("Stronger Foot: $strongFoot")
            appendLine("Weak Foot Accuracy: $weakFootAcc")
            appendLine("Weak Foot Frequency: $weakFootFreq")
            appendLine("--------------------------------")
            appendLine("Attack: $pAttack")
            appendLine("Defence: $pDefence")
            appendLine("Balance: $pBalance")
            appendLine("Stamina: $pStamina")
            appendLine("Top Speed: $pTopSpeed")
            appendLine("Acceleration: $pAccel")
            appendLine("Response: $pResponse")
            appendLine("Agility: $pAgility")
            appendLine("Dribble Accuracy: $pDribAcc")
            appendLine("Dribble Speed: $pDribSpd")
            appendLine("Short Pass Accuracy: $pSPAcc")
            appendLine("Short Pass Speed: $pSPSpd")
            appendLine("Long Pass Accuracy: $pLPAcc")
            appendLine("Long Pass Speed: $pLPSpd")
            appendLine("Shot Accuracy: $pShotAcc")
            appendLine("Shot Power: $pShotPow")
            appendLine("Shot Technique: $pShotTech")
            appendLine("Free Kick Accuracy: $pFKAcc")
            appendLine("Swerve: $pSwerve")
            appendLine("Header: $pHeader")
            appendLine("Jump: $pJump")
            appendLine("Technique: $pTech")
            appendLine("Aggression: $pAgg")
            appendLine("Mentality: $pMentality")
            appendLine("Goal Keeping Skills: $pGK")
            appendLine("Team Work: $pTeam")
            appendLine("--------------------------------")
            appendLine("Special Abilities: ${specials.ifEmpty { listOf("Ninguna") }.joinToString(", ")}")
        }

        return ConversionResult(name, fileName, output)
    }
}
