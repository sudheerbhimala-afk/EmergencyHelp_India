package com.example.emergencyhelp_india.data.repository

import com.example.emergencyhelp_india.R
import com.example.emergencyhelp_india.data.model.FirstAidGuide

object FirstAidRepository {

    val guides: List<FirstAidGuide> = listOf(
        FirstAidGuide(
            id = "cpr",
            title = "Adult Hands-Only CPR",
            hindiTitle = "हृदय गति रुकने पर सीपीआर (CPR)",
            emergencyNumber = "108",
            summary = "Immediate hands-only chest compressions can double or triple a cardiac arrest victim's chance of survival.",
            steps = listOf(
                "Check responsiveness: Tap victim's shoulders firmly and shout 'Are you okay?'.",
                "Call 108 / 112 immediately or instruct a bystander to call.",
                "Position victim on their back on a firm, flat surface (floor/ground).",
                "Place the heel of one hand in the center of the chest. Interlock your other hand on top.",
                "Push hard and fast: Push down at least 2 inches at a rate of 100-120 beats per minute (to the rhythm of 'Stayin' Alive').",
                "Allow complete chest recoil between each compression. Do not stop until paramedics arrive."
            ),
            dos = listOf(
                "Keep your arms locked straight and use your upper body weight.",
                "Continue compressions without taking long breaks.",
                "Rotate rescuers every 2 minutes if tired."
            ),
            donts = listOf(
                "Do NOT stop compressions to check pulse repeatedly.",
                "Do NOT perform rescue breaths if you are not trained; hands-only compressions are vital."
            ),
            iconRes = R.drawable.ic_ambulance,
            videoUrl = "https://www.youtube.com/watch?v=pk53b_eweyA",
            videoTitle = "Watch CPR Video Guide (Hands-Only CPR Demo)"
        ),
        FirstAidGuide(
            id = "heart_attack",
            title = "Heart Attack Response",
            hindiTitle = "हार्ट अटैक के लक्षण एवं प्राथमिक उपचार",
            emergencyNumber = "108",
            summary = "Signs include crushing chest tightness, pain radiating to left arm/jaw, cold sweat, nausea and shortness of breath.",
            steps = listOf(
                "Call 108 or 112 immediately. Golden hour medical care is critical.",
                "Keep the person calm, seated or in half-sitting position with knees bent and head supported.",
                "Loosen tight clothing around neck, chest, and waist.",
                "If prescribed, administer their Nitroglycerin tablet or Sorbitrate under tongue.",
                "If not allergic and advised by emergency operator, have them chew 1 regular Aspirin (300mg).",
                "Be ready to begin CPR if the person loses consciousness or stops breathing normally."
            ),
            dos = listOf(
                "Keep the patient rested and calm; avoid all physical exertion.",
                "Ensure maximum fresh air ventilation in the room."
            ),
            donts = listOf(
                "Do NOT allow them to walk, climb stairs, or drive to the hospital.",
                "Do NOT give water or food if patient is drowsy or vomiting."
            ),
            iconRes = R.drawable.ic_first_aid,
            videoUrl = "https://www.youtube.com/watch?v=gDwt7dD3awc",
            videoTitle = "Watch Heart Attack First Aid Guide (BHF)"
        ),
        FirstAidGuide(
            id = "snake_bite",
            title = "Snake Bite Protocol",
            hindiTitle = "सांप के काटने पर जीवन रक्षक प्रोटोकॉल",
            emergencyNumber = "108",
            summary = "India is home to the 'Big Four' venomous snakes (Cobra, Russell's Viper, Saw-scaled Viper, Krait). Antivenom (ASV) is the only cure.",
            steps = listOf(
                "Call 108 immediately. Rush victim to the nearest government civil hospital or primary health center (PHC) equipped with Anti-Snake Venom (ASV).",
                "Immobilize the bitten limb using a splint or sling. Keep limb at or below heart level.",
                "Keep the victim completely motionless and calm. Movement accelerates venom absorption.",
                "Remove tight rings, bangles, watches, or shoes before swelling begins.",
                "Gently wash the wound area with clean water or sterile saline."
            ),
            dos = listOf(
                "Note physical appearance or markings of the snake safely if possible (do NOT try to catch it).",
                "Keep victim calm and reassured to keep heart rate low."
            ),
            donts = listOf(
                "CRITICAL: Do NOT cut the wound or try to suck out venom with mouth.",
                "Do NOT apply a tight tourniquet (can cause gangrene and limb amputation).",
                "Do NOT apply ice, herbal remedies, potassium permanganate, or electric shock."
            ),
            iconRes = R.drawable.ic_warning,
            videoUrl = "https://www.youtube.com/watch?v=p4vWbYwG750",
            videoTitle = "Watch Snake Bite First Aid Guide (St John Ambulance)"
        ),
        FirstAidGuide(
            id = "severe_bleeding",
            title = "Severe Bleeding & Hemorrhage",
            hindiTitle = "गंभीर रक्तस्राव नियंत्रण",
            emergencyNumber = "108",
            summary = "Uncontrolled arterial bleeding can lead to shock and death in minutes. Direct pressure is the fastest remedy.",
            steps = listOf(
                "Apply direct, firm, and continuous pressure to the bleeding wound using sterile gauze or clean cloth.",
                "Maintain constant pressure without lifting the cloth to check.",
                "If blood soaks through, add another layer of cloth directly on top without removing original cloth.",
                "Elevate the wounded limb above heart level if no bone fracture is suspected.",
                "For severe limb bleeding unresponsive to direct pressure, apply an approved tourniquet 2-3 inches above wound (never over a joint).",
                "Keep patient warm with a blanket to prevent hypothermia and shock."
            ),
            dos = listOf(
                "Use clean or sterile materials whenever possible.",
                "Note the exact time a tourniquet is applied."
            ),
            donts = listOf(
                "Do NOT remove embedded objects (knife, glass) from the wound; pad around them.",
                "Do NOT loosen or remove tourniquet once placed except by trained doctors."
            ),
            iconRes = R.drawable.ic_first_aid,
            videoUrl = "https://www.youtube.com/watch?v=NxO5LhppPFE",
            videoTitle = "Watch Severe Bleeding First Aid Guide (St John Ambulance)"
        ),
        FirstAidGuide(
            id = "choking",
            title = "Choking (Heimlich Maneuver)",
            hindiTitle = "गले में खाना अटकना (हेमलिच पैंतरेबाज़ी)",
            emergencyNumber = "112",
            summary = "Universal choking sign: hands clutching the throat, unable to speak, cough, or breathe.",
            steps = listOf(
                "Ask 'Are you choking?'. If they cannot talk or cough, act immediately.",
                "Stand behind the victim and wrap your arms around their waist.",
                "Make a fist with one hand and place thumb side against victim's abdomen slightly above navel.",
                "Grasp your fist with your other hand.",
                "Deliver quick, upward and inward abdominal thrusts until object is expelled.",
                "For infants: Deliver 5 gentle back blows followed by 5 chest thrusts using 2 fingers."
            ),
            dos = listOf(
                "Encourage forceful coughing if victim is still making sounds or coughing.",
                "Call 112 if victim becomes unresponsive and initiate CPR."
            ),
            donts = listOf(
                "Do NOT perform blind finger sweeps in the mouth (can push object deeper).",
                "Do NOT deliver abdominal thrusts on infants under 1 year (use back slaps)."
            ),
            iconRes = R.drawable.ic_first_aid,
            videoUrl = "https://www.youtube.com/watch?v=PA9hpOnvtCk",
            videoTitle = "Watch Choking First Aid Guide (St John Ambulance)"
        ),
        FirstAidGuide(
            id = "burns",
            title = "Burns & Scalds",
            hindiTitle = "जलने व फफोले पर प्राथमिक उपचार",
            emergencyNumber = "108",
            summary = "Immediate cooling within the first seconds reduces burn depth and tissue damage significantly.",
            steps = listOf(
                "Immediately hold burn under cool, gentle running tap water for 15-20 minutes.",
                "Gently remove tight clothes, rings or jewelry from the area before swelling starts.",
                "Cover the burned area loosely with sterile cling wrap or clean non-stick dressing.",
                "Call 108 / 112 for deep burns, electrical burns, chemical burns, or burns on face/hands."
            ),
            dos = listOf(
                "Use clean, cool tap water (15°C - 25°C).",
                "Keep victim warm; large wet compresses can cause hypothermia."
            ),
            donts = listOf(
                "Do NOT apply ice, icy cold water, toothpaste, butter, or oil on burns.",
                "Do NOT pop or burst blisters; skin is a natural protective barrier.",
                "Do NOT peel away clothing stuck to charred skin."
            ),
            iconRes = R.drawable.ic_fire,
            videoUrl = "https://www.youtube.com/watch?v=EaJmzB8YgS0",
            videoTitle = "Watch Burns & Scalds First Aid Guide (St John Ambulance)"
        ),
        FirstAidGuide(
            id = "dog_bite",
            title = "Dog & Animal Bite (Rabies Safety)",
            hindiTitle = "कुत्ते के काटने पर रैबीज से बचाव",
            emergencyNumber = "108",
            summary = "Rabies is 100% fatal once symptoms appear, but 100% preventable with immediate Post-Exposure Prophylaxis (PEP).",
            steps = listOf(
                "Immediately wash the bite/scratch wound vigorously under running tap water with detergent soap for at least 15 full minutes.",
                "Apply antiseptic like Povidone Iodine (Betadine) after washing.",
                "Visit the nearest government or private hospital within 24 hours for Anti-Rabies Vaccine (ARV).",
                "For severe category III bites (deep puncture, bleeding), Rabies Immunoglobulin (RIG) infiltration is mandatory.",
                "Follow the full 4-dose or 5-dose vaccine schedule (Days 0, 3, 7, 14, 28)."
            ),
            dos = listOf(
                "Wash immediately; soapy water dissolves the lipid envelope of the rabies virus.",
                "Observe the biting animal for 10 days if possible."
            ),
            donts = listOf(
                "Do NOT apply chili powder, lime, soil, or cow dung on animal bites.",
                "Do NOT delay or skip any scheduled rabies vaccine dose.",
                "Do NOT suture the bite wound immediately unless strictly required."
            ),
            iconRes = R.drawable.ic_shield,
            videoUrl = "https://www.youtube.com/watch?v=0tWwQ0oWkX0",
            videoTitle = "Watch Animal & Dog Bite First Aid Guide (WHO / Mayo Clinic)"
        ),
        FirstAidGuide(
            id = "electric_shock",
            title = "Electric Shock & High Voltage",
            hindiTitle = "बिजली का करंट लगने पर राहत",
            emergencyNumber = "112",
            summary = "Never touch a victim who is still in contact with an active electric circuit.",
            steps = listOf(
                "First ensure your own safety: Immediately shut off main circuit breaker or unplug equipment.",
                "If power cannot be cut, use a dry, non-conductive object (dry wooden broom stick, PVC pipe, thick folded dry towel) to separate victim from wire.",
                "Call 112 / 108 immediately.",
                "Check for breathing. If absent, start hands-only CPR immediately.",
                "Treat burns if present and keep victim lying down and warm."
            ),
            dos = listOf(
                "Stand on dry rubber or wooden surface while attempting rescue.",
                "Check for entry and exit burn wounds."
            ),
            donts = listOf(
                "Do NOT touch the person with bare hands if current is still running.",
                "Do NOT use damp wood, metal rods, or wet ropes."
            ),
            iconRes = R.drawable.ic_warning,
            videoUrl = "https://www.youtube.com/watch?v=1oW_lQ2h4-w",
            videoTitle = "Watch Electric Shock First Aid Guide (St John Ambulance)"
        )
    )
}
