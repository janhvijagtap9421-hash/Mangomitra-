package com.example.data.agronomy

import com.example.data.model.AppLanguage

data class MangoGuideSection(
    val id: String,
    val titleEn: String,
    val titleMr: String,
    val titleHi: String,
    val summaryEn: String,
    val summaryMr: String,
    val summaryHi: String,
    val detailsEn: List<String>,
    val detailsMr: List<String>,
    val detailsHi: List<String>
) {
    fun title(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> titleEn
        AppLanguage.MARATHI -> titleMr
        AppLanguage.HINDI -> titleHi
    }

    fun summary(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> summaryEn
        AppLanguage.MARATHI -> summaryMr
        AppLanguage.HINDI -> summaryHi
    }

    fun details(lang: AppLanguage): List<String> = when (lang) {
        AppLanguage.ENGLISH -> detailsEn
        AppLanguage.MARATHI -> detailsMr
        AppLanguage.HINDI -> detailsHi
    }
}

object MangoGuideContent {
    val sections: List<MangoGuideSection> = listOf(
        MangoGuideSection(
            id = "varieties",
            titleEn = "1. Suitable Mango Varieties (Nashik & Maharashtra)",
            titleMr = "१. नाशिक व महाराष्ट्रासाठी योग्य आंबा जाती",
            titleHi = "1. नासिक व महाराष्ट्र हेतु उपयुक्त आम किस्में",
            summaryEn = "Kesar, Alphonso, Rajapuri, Ratna & Totapuri adapted to Nashik.",
            summaryMr = "नाशिक हवामानास उपयुक्त केशर, हापूस, राजापुरी, रत्ना व तोतापुरी.",
            summaryHi = "नासिक के लिए अनुकूल केसर, अल्फांसो, राजापुरी, रत्ना और तोतापुरी।",
            detailsEn = listOf(
                "Kesar: Most popular commercial cultivar in Nashik & Marathwada; sweet saffron pulp, regular bearer, good export and processing demand.",
                "Alphonso (Hapus): Premium quality aroma & taste; thrives best in well-drained sites with careful spongy-tissue management.",
                "Ratna & Sindhu: MPKV/BSKKV hybrids resistant to spongy tissue with regular bearing.",
                "Rajapuri & Totapuri: High-yielding cultivars widely grown in Maharashtra for pickling, pulp processing, and table use."
            ),
            detailsMr = listOf(
                "केशर: नाशिक व महाराष्ट्रात सर्वाधिक लोकप्रिय व्यावसायिक जात; केशरी गर, गोड चव, नियमित फळधारणा आणि निर्यातीस उत्तम.",
                "हापूस (अल्फान्सो): उत्कृष्ट सुगंध आणि चव; चांगला निचरा असलेल्या जमिनीत साका (Spongy tissue) व्यवस्थापनासह उत्तम येतो.",
                "रत्ना व सिंधू: डॉ. बाळासाहेब सावंत कोकण कृषी विद्यापीठाने विकसित केलेल्या साका-प्रतिकारक जाती.",
                "राजापुरी व तोतापुरी: लोणचे, पल्प प्रक्रिया आणि अधिक उत्पादनासाठी महाराष्ट्रात उपयुक्त."
            ),
            detailsHi = listOf(
                "केसर: नासिक और महाराष्ट्र की प्रमुख व्यावसायिक किस्म; केसरिया गूदा, नियमित फलन और निर्यात के लिए उत्तम।",
                "अल्फांसो (हापुस): प्रीमियम स्वाद व सुगंध; अच्छी जल निकासी वाली मिट्टी में स्पंजी टिश्यू प्रबंधन के साथ उपयुक्त।",
                "रत्ना और सिंधु: स्पंजी टिश्यू प्रतिरोधी उन्नत संकर किस्में।",
                "राजापुरी और तोतापुरी: अचार, पल्प प्रसंस्करण और अधिक उपज के लिए उपयुक्त।"
            )
        ),
        MangoGuideSection(
            id = "soil",
            titleEn = "2. Soil Requirements",
            titleMr = "२. जमिनीची निवड आणि आवश्यकता",
            titleHi = "2. मिट्टी की आवश्यकता",
            summaryEn = "Deep, well-drained loam or medium black soil with pH 5.5–7.5.",
            summaryMr = "चांगला निचरा असलेली खोल दोमट किंवा मध्यम काळी जमीन (pH ५.५–७.५).",
            summaryHi = "गहरी, अच्छी जल निकासी वाली दोमट या मध्यम काली मिट्टी (pH 5.5–7.5)।",
            detailsEn = listOf(
                "Minimum 1.5 to 2.0 m soil depth free of hard rock pan or high water table.",
                "Avoid waterlogged heavy clay and excessively calcareous soils (high free lime causes micronutrient chlorosis).",
                "Ideal soil pH range in Nashik orchards: 5.5 to 7.5."
            ),
            detailsMr = listOf(
                "किमान १.५ ते २ मीटर खोल, पाण्याचा उत्तम निचरा होणारी जमीन असावी.",
                "पाणी साचणारी भारी काळी किंवा अति चुनखडीची जमीन टाळा (चुनखडीमुळे लोह/झिंक कमतरता येते).",
                "आदर्श मातीचा सामू (pH): ५.५ ते ७.५."
            ),
            detailsHi = listOf(
                "कम से कम 1.5 से 2 मीटर गहरी और कठोर चट्टान रहित मिट्टी चुनें।",
                "जलभराव वाली भारी मिट्टी या अधिक चूने वाली मिट्टी से बचें।",
                "उपयुक्त मिट्टी का pH: 5.5 से 7.5।"
            )
        ),
        MangoGuideSection(
            id = "climate",
            titleEn = "3. Climate Requirements (Nashik Context)",
            titleMr = "३. हवामान आवश्यकता (नाशिक परिसर)",
            titleHi = "3. जलवायु आवश्यकता (नासिक क्षेत्र)",
            summaryEn = "Dry cool winter aids flowering; frost & unseasonal rain harm panicles.",
            summaryMr = "थंड व कोरडा हिवाळा मोहोरासाठी पोषक; धुके व अवकाळी पाऊस हानिकारक.",
            summaryHi = "शुष्क ठंडी सर्दी बौर के लिए अनुकूल; पाला व बेमौसम बारिश हानिकारक।",
            detailsEn = listOf(
                "Optimum growth temperature: 24°C to 30°C; cool dry spell (12–16°C night temp) in Nov–Dec triggers uniform flowering.",
                "High humidity or unseasonal winter rain during Dec–Feb encourages Powdery Mildew and Anthracnose.",
                "In cold Nashik pockets (Niphad/Dindori), protect young grafts from winter frost using dry grass thatch or light night irrigation."
            ),
            detailsMr = listOf(
                "योग्य तापमान: २४°C ते ३०°C; नोव्हेंबर–डिसेंबरमधील कोरडी थंडी (१२–१६°C) एकसमान मोहोर येण्यास मदत करते.",
                "डिसेंबर–फेब्रुवारीमध्ये ढगाळ हवामान किंवा पाऊस आल्यास भुरी व करपा वाढतो.",
                "निफाड/दिंडोरी भागात कडाक्याच्या थंडीत नवीन कलमांचे गवताच्या आच्छादनाने थंडीपासून संरक्षण करा."
            ),
            detailsHi = listOf(
                "अनुकूल तापमान: 24°C से 30°C; नवंबर–दिसंबर की शुष्क ठंड एकसमान बौर लाती है।",
                "दिसंबर–फरवरी में बादल व बारिश से पाउडरी मिल्ड्यू व एंथ्रेक्नोज बढ़ता है।",
                "निफाड़/दिंडोरी जैसे ठंडे क्षेत्रों में नए पौधों को पाले से बचाने के लिए मल्चिंग व सुरक्षा करें।"
            )
        ),
        MangoGuideSection(
            id = "planting",
            titleEn = "4. Planting Methods & Spacing",
            titleMr = "४. लागवड पद्धती आणि अंतर",
            titleHi = "4. रोपण विधि और दूरी",
            summaryEn = "Pit preparation (1x1x1m) and monsoon planting with grafted saplings.",
            summaryMr = "१×१×१ मी खड्डे, शेणखत मिश्रण आणि पावसाळ्यातील कलम लागवड.",
            summaryHi = "1×1×1 मी गड्ढे, गोबर खाद भराव और मानसून में कलम रोपण।",
            detailsEn = listOf(
                "Traditional spacing: 10m x 10m (~40 trees/acre). High-density Kesar spacing: 5m x 5m (~160 trees/acre) with annual canopy pruning.",
                "Dig 1m x 1m x 1m pits in April–May, solarize for 2–3 weeks, and refill with topsoil + 30–40 kg well-rotted FYM + 1 kg SSP.",
                "Plant certified grafted saplings (Veneer/Stone graft) in June–July keeping graft union 15 cm above soil level."
            ),
            detailsMr = listOf(
                "पारंपरिक अंतर: १०×१० मी (एकरला ~४० झाडे). केशरसाठी सघन लागवड: ५×५ मी (~१६० झाडे/एकर) नियमित छाटणीसह.",
                "एप्रिल–मे मध्ये १×१×१ मीटर खड्डे खोदून उन्हात तापू द्या; नंतर वरची माती + ३०–४० किलो कुजलेले शेणखत + १ किलो SSP ने भरा.",
                "जून–जुलैमध्ये खात्रीशीर कलमे लावा; कलमाचा जोड जमिनीपासून १५ सेमी वर ठेवा."
            ),
            detailsHi = listOf(
                "पारंपरिक दूरी: 10×10 मी (~40 पेड़/एकड़)। केसर हेतु सघन बागवानी: 5×5 मी (~160 पेड़/एकड़) नियमित छंटाई के साथ।",
                "अप्रैल–मई में 1×1×1 मी गड्ढे खोदकर धूप दिखाएं, फिर ऊपरी मिट्टी + 30–40 किग्रा सड़ी गोबर खाद + 1 किग्रा SSP भरें।",
                "जून–जुलाई में प्रमाणित कलम लगाएं और कलम का जोड़ जमीन से 15 सेमी ऊपर रखें।"
            )
        ),
        MangoGuideSection(
            id = "orchard_mgmt",
            titleEn = "5. Orchard Management & Canopy Pruning",
            titleMr = "५. बाग व्यवस्थापन आणि छाटणी",
            titleHi = "5. बाग प्रबंधन और छंटाई",
            summaryEn = "Training young trees, center-opening pruning, and orchard sanitation.",
            summaryMr = "वळण देणे, मध्यभाग मोकळा ठेवणे आणि बागेची स्वच्छता.",
            summaryHi = "पौधों को आकार देना, केंद्र खोलना और बाग स्वच्छता।",
            detailsEn = listOf(
                "Remove rootstock sprouts below the graft union immediately.",
                "Train single clean trunk up to 75–90 cm, then allow 3–4 well-spaced primary scaffold branches.",
                "After harvest (June), prune dead, diseased, criss-crossing branches and open center for sunlight & airflow."
            ),
            detailsMr = listOf(
                "कलमाच्या जोडाखाली येणारे जंगली फुटवे ताबडतोब काढा.",
                "जमिनीपासून ७५–९० सेमी उंचीपर्यंत सरळ खोड ठेवून ३–४ मुख्य फांद्या वाढवा.",
                "काढणीनंतर जूनमध्ये रोगट, वाळलेल्या व दाट फांद्या छाटून झाडात हवा व सूर्यप्रकाश खेळता ठेवा."
            ),
            detailsHi = listOf(
                "कलम के जोड़ के नीचे निकलने वाले जंगली कल्ले तुरंत हटाएं।",
                "जमीन से 75–90 सेमी तक सीधा तना रखकर 3–4 मुख्य शाखाएं विकसित करें।",
                "तुड़ाई के बाद जून में सूखी, रोगग्रस्त व घनी टहनियों की छंटाई करें ताकि धूप और हवा अंदर जाए।"
            )
        ),
        MangoGuideSection(
            id = "irrigation",
            titleEn = "6. Irrigation Practices",
            titleMr = "६. पाणी व्यवस्थापन (ठिबक सिंचन)",
            titleHi = "6. सिंचाई प्रबंधन",
            summaryEn = "Pre-flowering moisture stress followed by drip irrigation at fruit set.",
            summaryMr = "मोहोरापूर्वी ताण आणि फळधारणेनंतर नियमित ठिबक सिंचन.",
            summaryHi = "बौर से पहले हल्का तनाव और फल लगने पर ड्रिप सिंचाई।",
            detailsEn = listOf(
                "Young orchards (1–3 yrs): Irrigate regularly every 4–7 days in dry season for steady root establishment.",
                "Bearing trees: Withhold irrigation for 45–60 days during Oct–Nov to discourage vegetative flush and encourage flower bud differentiation.",
                "Resume drip irrigation once 50%+ fruit set reaches pea size; maintain consistent moisture through marble stage to cut fruit drop."
            ),
            detailsMr = listOf(
                "लहान झाडे (१–३ वर्षे): कोरड्या हंगामात दर ४–७ दिवसांनी नियमित पाणी द्या.",
                "फळधारक झाडे: ऑक्टोबर–नोव्हेंबरमध्ये ४५–६० दिवस पाणी बंद करून ताण द्या जेणेकरून चांगला मोहोर येईल.",
                "फळ वाटाण्याएवढे झाल्यावर नियमित ठिबक सिंचन सुरू करा; यामुळे उन्हाळी फळगळ कमी होते."
            ),
            detailsHi = listOf(
                "नए पेड़ (1–3 वर्ष): शुष्क मौसम में हर 4–7 दिन में नियमित सिंचाई करें।",
                "फलदार पेड़: अक्टूबर–नवंबर में 45–60 दिन सिंचाई रोककर तनाव दें जिससे अच्छा बौर आए।",
                "मटर बराबर फल बनने पर ड्रिप सिंचाई शुरू करें ताकि फल झड़ना रुके।"
            )
        ),
        MangoGuideSection(
            id = "flowering",
            titleEn = "7. Flowering (Mohar) Management",
            titleMr = "७. मोहोर (फुलोरा) व्यवस्थापन",
            titleHi = "7. बौर (फूल) प्रबंधन",
            summaryEn = "Protecting pollinators, balanced nutrition, and bloom monitoring.",
            summaryMr = "मधमाश्यांचे संरक्षण, संतुलित पोषण आणि मोहोर निरीक्षण.",
            summaryHi = "परागणकों की सुरक्षा, संतुलित पोषण और बौर निगरानी।",
            detailsEn = listOf(
                "Avoid Nitrogen fertilizers and unverified growth hormones right before bloom.",
                "NEVER spray broad-spectrum insecticides during full bloom—honeybees and flies are vital for mango pollination.",
                "Use only approved fungicides if Powdery Mildew or Anthracnose symptoms begin on panicles."
            ),
            detailsMr = listOf(
                "मोहोर येण्यापूर्वी नत्रयुक्त खते किंवा अनधिकृत संजीवके वापरू नका.",
                "पूर्ण फुलोऱ्यात कीटकनाशक फवारणी करू नका; मधमाश्या परागीभवनासाठी अत्यंत आवश्यक आहेत.",
                "मोहोरावर भुरी किंवा करप्याची सुरुवात दिसल्यास शिफारस केलेली बुरशीनाशके वेळेत वापरा."
            ),
            detailsHi = listOf(
                "बौर आने से पहले नाइट्रोजन खाद या अनधिकृत रसायन न डालें।",
                "पूर्ण खिले बौर पर कीटनाशक कभी न छिड़कें—मधुमक्खियां परागण के लिए आवश्यक हैं।",
                "रोग के शुरुआती लक्षण दिखने पर ही अनुशंसित फफूंदनाशी का प्रयोग करें।"
            )
        ),
        MangoGuideSection(
            id = "fruit_dev",
            titleEn = "8. Fruit Setting & Fruit Development",
            titleMr = "८. फळधारणा आणि फळ विकास",
            titleHi = "8. फल लगना और फल विकास",
            summaryEn = "Managing fruit drop with drip moisture, mulch, and Potash nutrition.",
            summaryMr = "आच्छादन, ठिबक सिंचन आणि पालाश द्वारे फळगळ नियंत्रण.",
            summaryHi = "मल्चिंग, ड्रिप और पोटाश से फल झड़ना रोकना।",
            detailsEn = listOf(
                "Natural thinning happens at pinhead/pea stage; sudden irrigation fluctuations increase marble-stage drop.",
                "Mulch tree basins with dry leaves or straw (10 cm thick) to keep soil cool and conserve moisture.",
                "Split Potash (K2O) application improves fruit weight, color, and TSS sweetness in Kesar & Alphonso."
            ),
            detailsMr = listOf(
                "पाण्याच्या अनियमितपणामुळे लिंबू आकाराची फळे गळतात; नियमित ओलावा टिकवा.",
                "झाडाच्या आळ्यात वाळलेल्या गवताचे किंवा पाचोळ्याचे १० सेमी आच्छादन (Mulching) करा.",
                "पालाश (K2O) आणि सूक्ष्मअन्नद्रव्यांमुळे फळांचे वजन, रंग आणि गोडी वाढते."
            ),
            detailsHi = listOf(
                "सिंचाई में उतार-चढ़ाव से छोटे फल झड़ते हैं; नियमित नमी बनाए रखें।",
                "पेड़ के थाले में सूखी घास/पत्तों की 10 सेमी मल्चिंग करें।",
                "पोटाश (K2O) के संतुलित प्रयोग से केसर व अल्फांसो में वजन, रंग व मिठास बढ़ती है।"
            )
        ),
        MangoGuideSection(
            id = "pest_disease",
            titleEn = "9. Integrated Disease & Pest Management",
            titleMr = "९. एकात्मिक कीड व रोग व्यवस्थापन",
            titleHi = "9. एकीकृत कीट एवं रोग प्रबंधन",
            summaryEn = "IPM for Anthracnose, Powdery Mildew, Hoppers, Mealybug & Fruit Fly.",
            summaryMr = "करपा, भुरी, तुडतुडे, पिठ्या ढेकूण आणि फळमाशीचे नियंत्रण.",
            summaryHi = "एंथ्रेक्नोज, चूर्णिल आसिता, फुदका, मिलीबग व फल मक्खी नियंत्रण।",
            detailsEn = listOf(
                "Anthracnose & Bacterial Canker: Prune infected twigs, apply Bordeaux/Copper Oxychloride preventive spray.",
                "Powdery Mildew: Watch cool humid mornings during Jan–Feb; use Wettable Sulphur (below 32°C) or Hexaconazole.",
                "Fruit Fly: Install Methyl Eugenol pheromone traps (4 traps/acre) 45 days before harvest; collect & destroy fallen fruits.",
                "Mealy Bug: Band trunks with 30 cm slippery polythene sheets in Dec–Jan and rake soil around basins."
            ),
            detailsMr = listOf(
                "करपा व जिवाणूजन्य कर्करोग: रोगट फांद्या छाटा व कॉपर ऑक्सिक्लोराईड प्रतिबंधात्मक फवारणी करा.",
                "भुरी रोग: जानेवारी–फेब्रुवारीतील थंड आर्द्र सकाळी पाण्यात विरघळणारे गंधक (३२°C खाली) किंवा हेक्झाकोनॅझोल वापरा.",
                "फळमाशी: काढणीपूर्वी ४५ दिवस एकरी ४ मिथाईल युजेनॉल कामगंध सापळे लावा; गळलेली फळे नष्ट करा.",
                "पिठ्या ढेकूण: डिसेंबर–जानेवारीत खोडाला ३० सेमी प्लास्टिक पट्टी बांधा."
            ),
            detailsHi = listOf(
                "एंथ्रेक्नोज व कैंकर: रोगग्रस्त टहनियां काटें और कॉपर ऑक्सीक्लोराइड का छिड़काव करें।",
                "पाउडरी मिल्ड्यू: जनवरी–फरवरी में घुलनशील गंधक (32°C से कम पर) या हेक्साकोनाजोल का छिड़काव करें।",
                "फल मक्खी: तुड़ाई से 45 दिन पहले 4 मिथाइल यूजिनॉल ट्रैप/एकड़ लगाएं और गिरे फल नष्ट करें।",
                "मिलीबग: दिसंबर–जनवरी में तने पर 30 सेमी पॉलिथीन पट्टी बांधें।"
            )
        ),
        MangoGuideSection(
            id = "harvesting",
            titleEn = "10. Harvesting & Post-Harvest Practices",
            titleMr = "१०. काढणी आणि काढणीपश्चात तंत्रज्ञान",
            titleHi = "10. तुड़ाई और तुड़ाई के बाद के उपाय",
            summaryEn = "Harvest at 80–85% maturity with 1 cm stalk; zero carbide ripening.",
            summaryMr = "८०–८५% पक्वतेवर देठासह काढणी; कॅल्शियम कार्बाईड वापरू नका.",
            summaryHi = "80–85% परिपक्वता पर डंठल सहित तुड़ाई; कार्बाइड का उपयोग न करें।",
            detailsEn = listOf(
                "Harvest indicators: Outgrown shoulders above stem base, sunken pedicel pit, and specific gravity ~1.01–1.02.",
                "Use mango harvester with net and keep 1 cm stalk attached to prevent sap burn on fruit skin.",
                "De-sap fruits upside down on racks, wash & grade, and ripen naturally in ventilated boxes (never use banned calcium carbide)."
            ),
            detailsMr = listOf(
                "काढणीची खूण: देठाजवळील खांदे वर येणे, फळाची घनता १.०१–१.०२ होणे आणि पाडा लागणे.",
                "जाळीदार आंबा झेल्याने १ सेमी देठासह फळे काढा जेणेकरून चिकाचा डाग फळावर पडणार नाही.",
                "देठाचा चीक निथळून स्वच्छ प्रतवारी करा; रसायनांशिवाय (कॅल्शियम कार्बाईड टाळून) नैसर्गिकरीत्या पिकवा."
            ),
            detailsHi = listOf(
                "पक्वता पहचान: डंठल के पास कंधे उभरना और विशिष्ट घनत्व 1.01–1.02 होना।",
                "जालीदार हार्वेस्टर से 1 सेमी डंठल के साथ फल तोड़ें ताकि रस (सैप) का दाग न लगे।",
                "फलों का रस सुखाकर ग्रेडिंग करें और बिना कैल्शियम कार्बाइड के सुरक्षित तरीके से पकाएं।"
            )
        )
    )
}
