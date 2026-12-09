package com.example.data

import com.example.model.FlashcardItem
import com.example.model.FormLevel
import com.example.model.HistoryChapter
import com.example.model.QuizQuestion
import com.example.model.StudySection
import com.example.model.TimelineEvent

object FormThreeCurriculum {

    val chapters: List<HistoryChapter> = listOf(
        HistoryChapter(
            id = "f3_ch1",
            number = 1,
            formLevel = FormLevel.FORM_THREE,
            title = "European Invasion of Africa & Colonization",
            eraLabel = "1884 – 1914",
            overview = "How the Industrial Revolution, strategic rivalries, and the Berlin Conference triggered the Scramble and Partition of Africa, and how African communities responded through resistance or collaboration.",
            readingMinutes = 7,
            sections = listOf(
                StudySection(
                    heading = "Reasons for the Scramble for Africa",
                    summary = "European powers competed for African territories due to interlocking economic, political, strategic, and humanitarian motives.",
                    keyPoints = listOf(
                        "Economic: Need for raw materials (cotton, rubber, minerals) and new markets for manufactured goods after the Industrial Revolution.",
                        "Political & Prestige: European nations measured global power by the size of overseas empires following German and Italian unification.",
                        "Strategic: Britain sought to protect the Nile River and the Suez Canal route to India.",
                        "Social & Humanitarian: Missionary societies pushed to spread Christianity, abolish the slave trade, and introduce Western education."
                    )
                ),
                StudySection(
                    heading = "The Berlin Conference (1884–1885)",
                    summary = "Convened by German Chancellor Otto von Bismarck to set peaceful rules for partitioning Africa among European rivals.",
                    keyPoints = listOf(
                        "Effective Occupation: Any power claiming a coastal territory had to notify others and establish administration and policing.",
                        "Free Navigation: The Congo and Niger rivers were declared open to international trade.",
                        "Spheres of Influence: European powers drew artificial borders without African representation, dividing ethnic communities.",
                        "Suppression of Slavery: Signatories pledged to end slave trade within their occupied spheres."
                    )
                ),
                StudySection(
                    heading = "African Responses: Resistance vs. Collaboration",
                    summary = "African societies did not accept colonial conquest passively; responses varied from armed resistance to strategic diplomacy.",
                    keyPoints = listOf(
                        "Primary Armed Resistance: Samori Toure (Mandinka Empire) used guerrilla tactics and modern weapons; Maji Maji Uprising (1905–1907) united southern Tanzanian groups.",
                        "Kenyan Resistance: The Nandi under Koitalel arap Samoei resisted British railway encroachment for 11 years (1895–1906); Mekatilili wa Menza led the Giriama.",
                        "Strategic Collaboration: Nabongo Mumia of Wanga and Chief Lenana of the Maasai allied with the British to gain protection against rivals or recover from famine and rinderpest.",
                        "Why Resistance Failed: Maxim machine guns, divide-and-rule tactics, natural calamities, and lack of unified continental command."
                    )
                )
            ),
            keyFigures = listOf("Otto von Bismarck", "Samori Toure", "Koitalel arap Samoei", "Nabongo Mumia", "Mekatilili wa Menza"),
            examTips = listOf(
                "Always group Scramble reasons into Economic, Political, Strategic, and Social categories for full essay marks.",
                "Contrast Samori Toure's prolonged resistance with Nabongo Mumia's collaboration using specific tactical examples."
            )
        ),
        HistoryChapter(
            id = "f3_ch2",
            number = 2,
            formLevel = FormLevel.FORM_THREE,
            title = "Establishment of Colonial Rule in Kenya",
            eraLabel = "1888 – 1923",
            overview = "From Imperial British East Africa Company administration to Protectorate status, the Uganda Railway, colonial land policies, and early Asian-settler tensions.",
            readingMinutes = 6,
            sections = listOf(
                StudySection(
                    heading = "Chartered Company & Protectorate Rule",
                    summary = "Britain initially relied on the Imperial British East Africa Company (IBEACO) before assuming direct state control in 1895.",
                    keyPoints = listOf(
                        "IBEACO (1888): Led by William Mackinnon; built trading forts and signed treaties with local rulers.",
                        "Why IBEACO Failed: Lack of adequate capital, poor transport, vast territory, and costly local resistance.",
                        "East Africa Protectorate (1895): The British government took over, shifting the capital from Mombasa to Nairobi in 1907."
                    )
                ),
                StudySection(
                    heading = "The Uganda Railway (1896–1901)",
                    summary = "Built from Mombasa to Kisumu (Port Florence) using 32,000 Indian coolie labourers to link Uganda with the coast.",
                    keyPoints = listOf(
                        "Challenges: Man-eating lions of Tsavo, tropical diseases (malaria), Nandi attacks, and steep Rift Valley terrain.",
                        "Impact: Opened the interior to European settlers, led to the growth of Nairobi and Nakuru, and introduced Indian commerce (dukas)."
                    )
                ),
                StudySection(
                    heading = "Land Policies & Devonshire White Paper (1923)",
                    summary = "Colonial ordinances alienated fertile highlands for settlers while restricting Africans to reserves.",
                    keyPoints = listOf(
                        "Crown Lands Ordinances (1902 & 1915): Declared unoccupied and African land as Crown Land for 999-year settler leases.",
                        "Devonshire White Paper (1923): Declared Kenya primarily an African territory whose interests must be paramount over immigrant races.",
                        "Outcome: Denied settlers self-government and restricted Asian immigration, though highlands remained reserved for Europeans."
                    )
                )
            ),
            keyFigures = listOf("Sir William Mackinnon", "Lord Delamere", "Olonana (Lenana)", "Duke of Devonshire"),
            examTips = listOf(
                "Memorize the 1923 Devonshire White Paper clauses—examiners frequently ask for its terms and impact on Africans, Asians, and Settlers."
            )
        ),
        HistoryChapter(
            id = "f3_ch3",
            number = 3,
            formLevel = FormLevel.FORM_THREE,
            title = "Colonial Administration Systems",
            eraLabel = "1890 – 1950",
            overview = "Comparison of British Indirect Rule, British Direct Rule, and French Assimilation & Association across African colonies.",
            readingMinutes = 6,
            sections = listOf(
                StudySection(
                    heading = "British Indirect Rule",
                    summary = "Championed by Lord Frederick Lugard in Northern Nigeria, governing Africans through existing traditional chiefs.",
                    keyPoints = listOf(
                        "Why Chosen: Shortage of British personnel, lack of funds, and desire to minimize African resistance.",
                        "Northern Nigeria: Worked well due to the centralized Sokoto Caliphate and existing Emir tax systems.",
                        "Kenya Adaptation: Chiefs were appointed by the British even among acephalous communities (e.g., Agikuyu), creating resentment over taxes and forced labour."
                    )
                ),
                StudySection(
                    heading = "British Direct Rule in Zimbabwe",
                    summary = "Applied in Southern Rhodesia where large European settler populations took direct control over administration.",
                    keyPoints = listOf(
                        "British South Africa Company (BSACo) dismantled the Ndebele and Shona political systems after the 1896–1897 Chimurenga war.",
                        "White minority rule marginalized African chiefs and enforced strict pass and land apportionment laws."
                    )
                ),
                StudySection(
                    heading = "French Assimilation & Association",
                    summary = "French policy aimed to turn Africans in the Four Communes of Senegal into culturally French citizens.",
                    keyPoints = listOf(
                        "Four Communes: Dakar, Rufisque, Saint-Louis, and Goree granted French citizenship, municipal voting, and parliamentary representation (Blaise Diagne).",
                        "Conditions for Assimilation: Fluency in French, conversion to Catholicism, monogamy, and Western education.",
                        "Shift to Association: Abandoned full assimilation due to high cost, cultural resistance, and fear of losing colonial labour; moved to respecting local customs."
                    )
                )
            ),
            keyFigures = listOf("Lord Frederick Lugard", "Blaise Diagne", "Cecil Rhodes"),
            examTips = listOf(
                "Be ready to compare Indirect Rule vs. Assimilation in a structured table or comparative essay."
            )
        ),
        HistoryChapter(
            id = "f3_ch4",
            number = 4,
            formLevel = FormLevel.FORM_THREE,
            title = "Social & Economic Developments in Colonial Kenya",
            eraLabel = "1900 – 1960",
            overview = "Transformation of agriculture, labour policies, missionary education, healthcare, and colonial urban centres.",
            readingMinutes = 5,
            sections = listOf(
                StudySection(
                    heading = "Settler Farming & Labour Exploitation",
                    summary = "The colonial economy relied on settler cash crops (coffee, tea, sisal, pyrethrum) supported by African labour.",
                    keyPoints = listOf(
                        "Hut and Poll Taxes: Forced African men to seek wage labour on European farms to pay cash taxes.",
                        "Kipande System (1920): Native Registration Ordinance required adult African men to carry a metal container with fingerprints to curb desertion.",
                        "Swynnerton Plan (1954): Allowed African smallholders to grow cash crops and obtain individual land title deeds."
                    )
                ),
                StudySection(
                    heading = "Education, Health & Urbanization",
                    summary = "Missionaries pioneered formal schooling and medical clinics while towns grew along the railway.",
                    keyPoints = listOf(
                        "Phelps-Stokes Commission (1924) & Beecher Report (1949): Recommended practical agricultural/technical education for Africans.",
                        "Independent Schools: Kikuyu Independent Schools Association (KISA) countered missionary bans on traditional practices.",
                        "Urban Growth: Nairobi, Mombasa, Kisumu, and Eldoret expanded as administrative, commercial, and transport hubs."
                    )
                )
            ),
            keyFigures = listOf("Lord Delamere", "R.J.M. Swynnerton", "Archdeacon Owen"),
            examTips = listOf(
                "Explain how taxation, land alienation, and the Kipande system worked together to guarantee cheap settler labour."
            )
        ),
        HistoryChapter(
            id = "f3_ch5",
            number = 5,
            formLevel = FormLevel.FORM_THREE,
            title = "Political Developments & Struggle for Independence",
            eraLabel = "1919 – 1963",
            overview = "Kenya's constitutional and armed journey from early welfare associations through the Mau Mau uprising to independence on 12 December 1963.",
            readingMinutes = 8,
            sections = listOf(
                StudySection(
                    heading = "Early Political Associations (1919–1939)",
                    summary = "Africans formed regional associations to protest land alienation, Kipande, and low wages.",
                    keyPoints = listOf(
                        "East African Association (EAA, 1921): Led by Harry Thuku; organized multi-ethnic protests until Thuku's arrest in 1922.",
                        "Kikuyu Central Association (KCA, 1924): Campaigned for return of alienated lands; Jomo Kenyatta became secretary in 1928 and edited Muigwithania.",
                        "Kavirondo Taxpayers Welfare Association & Ukamba Members Association: Opposed destocking and forced labour."
                    )
                ),
                StudySection(
                    heading = "Mau Mau Uprising & State of Emergency (1952–1960)",
                    summary = "Armed liberation struggle rooted in landlessness, colour bar, and stalled constitutional reforms.",
                    keyPoints = listOf(
                        "Key Leaders: Dedan Kimathi, Stanley Mathenge, Waruhiu Itote (General China), and Field Marshal Muthoni.",
                        "State of Emergency (Oct 1952): Governor Evelyn Baring arrested the Kapenguria Six (Kenyatta, Kaggia, Kubai, Kung'u Karumba, Ngei, Oneko).",
                        "Impact: Accelerated British willingness to negotiate African majority rule through the Lyttelton (1954) and Lennox-Boyd (1957) constitutions."
                    )
                ),
                StudySection(
                    heading = "Lancaster House Conferences & Independence",
                    summary = "Constitutional talks in London paved the way for multi-party elections and self-rule.",
                    keyPoints = listOf(
                        "KANU vs. KADU (1960): KANU favoured a strong unitary state; KADU championed Majimbo (regionalism) to protect smaller communities.",
                        "1st & 2nd Lancaster Conferences (1960, 1962): Established African majority in LegCo and a Majimbo independence framework.",
                        "1963 Milestones: Madaraka Day (1 June 1963, internal self-government) and Jamhuri Day (12 December 1963, full independence)."
                    )
                )
            ),
            keyFigures = listOf("Harry Thuku", "Dedan Kimathi", "Jomo Kenyatta", "Tom Mboya", "Ronald Ngala"),
            examTips = listOf(
                "Know all members of the Kapenguria Six and distinguish between 1 June 1963 (Madaraka) and 12 Dec 1963 (Jamhuri)."
            )
        ),
        HistoryChapter(
            id = "f3_ch6",
            number = 6,
            formLevel = FormLevel.FORM_THREE,
            title = "Rise of African Nationalism",
            eraLabel = "1945 – 1994",
            overview = "Case studies of liberation movements in Ghana, Mozambique, and South Africa shaped by post-WWII global anti-colonial momentum.",
            readingMinutes = 7,
            sections = listOf(
                StudySection(
                    heading = "Factors Behind Post-1945 Nationalism",
                    summary = "Both domestic grievances and international events accelerated decolonization after World War II.",
                    keyPoints = listOf(
                        "Internal: Western-educated elites, ex-servicemen returning with combat confidence, and economic exploitation.",
                        "External: 1941 Atlantic Charter (self-determination), 1945 Manchester Pan-African Congress, UN anti-colonial stance, and India's 1947 independence."
                    )
                ),
                StudySection(
                    heading = "Ghana, Mozambique & South Africa",
                    summary = "Three distinct liberation paths: constitutional mass mobilization, armed guerrilla war, and anti-apartheid struggle.",
                    keyPoints = listOf(
                        "Ghana (1957): Kwame Nkrumah split from UGCC to form CPP (1949), used Positive Action strikes, and became the first sub-Saharan African nation to win independence.",
                        "Mozambique (1975): Portuguese refusal to decolonize led Eduardo Mondlane and Samora Machel's FRELIMO to wage armed struggle from Tanzania.",
                        "South Africa (1994): Apartheid laws (1948) sparked defiance campaigns, Sharpeville Massacre (1960), Soweto Uprising (1976), ANC/MK struggle, and Nelson Mandela's 1994 democratic election."
                    )
                )
            ),
            keyFigures = listOf("Kwame Nkrumah", "Samora Machel", "Eduardo Mondlane", "Nelson Mandela", "Steve Biko"),
            examTips = listOf(
                "Compare why Ghana achieved independence peacefully while Mozambique required prolonged guerrilla warfare."
            )
        ),
        HistoryChapter(
            id = "f3_ch7",
            number = 7,
            formLevel = FormLevel.FORM_THREE,
            title = "Lives & Contributions of Kenyan Leaders",
            eraLabel = "1890 – 2011",
            overview = "Biographies and national legacies of key Kenyan statesmen, trade unionists, and environmental champions.",
            readingMinutes = 5,
            sections = listOf(
                StudySection(
                    heading = "Founding Fathers & Political Pioneers",
                    summary = "Key leaders shaped Kenya's liberation, trade unionism, multi-party democracy, and civic empowerment.",
                    keyPoints = listOf(
                        "Jomo Kenyatta: KCA secretary, KAU president, Kapenguria detainee, first Prime Minister (1963) & President (1964); championed Harambee.",
                        "Tom Mboya: Trade unionist (KFL), organized the Kennedy Airlifts sending hundreds of Kenyans to US universities, drafted Sessional Paper No. 10.",
                        "Jaramogi Oginga Odinga: Vice President (1964), formed KPU (1966) and FORD (1991), champion of multi-party democracy.",
                        "Ronald Ngala: Led KADU, championed regionalism (Majimbo), and facilitated unity by dissolving KADU into KANU in 1964."
                    )
                ),
                StudySection(
                    heading = "Post-Independence & Civic Leadership",
                    summary = "Leaders who transformed governance, education, and environmental justice.",
                    keyPoints = listOf(
                        "Daniel arap Moi: Second President (1978–2002), introduced Nyayo philosophy, school milk programme, and 8-4-4 education system.",
                        "Prof. Wangari Maathai: Founded the Green Belt Movement (1977), protected Uhuru Park & Karura Forest, first African woman to win the Nobel Peace Prize (2004)."
                    )
                )
            ),
            keyFigures = listOf("Jomo Kenyatta", "Tom Mboya", "Oginga Odinga", "Ronald Ngala", "Daniel arap Moi", "Wangari Maathai"),
            examTips = listOf(
                "For biography essays, cover Early Life, Role in Liberation/Trade Unions, Post-Independence Achievements, and Challenges."
            )
        ),
        HistoryChapter(
            id = "f3_ch8",
            number = 8,
            formLevel = FormLevel.FORM_THREE,
            title = "Formation, Structure & Functions of Government",
            eraLabel = "Constitutional Civics",
            overview = "How Kenya's electoral system and the three arms of national government—Legislature, Executive, and Judiciary—operate with checks and balances.",
            readingMinutes = 7,
            sections = listOf(
                StudySection(
                    heading = "Electoral Process & Principles",
                    summary = "Elections are managed by the Independent Electoral and Boundaries Commission (IEBC) every five years.",
                    keyPoints = listOf(
                        "Voter Eligibility: Kenyan citizen aged 18+, registered voter, of sound mind, not convicted of an election offence in past 5 years.",
                        "Six Elective Positions: President, Governor, Senator, Member of National Assembly, Woman Representative, and Member of County Assembly (MCA).",
                        "Electoral Principles: Universal suffrage, free and fair elections, secret ballot, transparency, and fair representation of minorities."
                    )
                ),
                StudySection(
                    heading = "The Three Arms of National Government",
                    summary = "Separation of powers prevents abuse of authority through mutual oversight.",
                    keyPoints = listOf(
                        "Legislature (Parliament): Bicameral—National Assembly (349 members + Speaker) and Senate (67 members + Speaker). Makes laws, approves national budget, and oversees the Executive.",
                        "Executive: Headed by the President, Deputy President, Cabinet Secretaries (14–22), Attorney-General, and Public Service. Formulates policy and implements laws.",
                        "Judiciary: Headed by the Chief Justice; Supreme Court, Court of Appeal, High Court, and Magistrates/Kadhis courts. Interprets the Constitution and administers justice."
                    )
                )
            ),
            keyFigures = listOf("Chief Justice", "Speaker of the National Assembly", "IEBC Chairperson"),
            examTips = listOf(
                "Memorize the exact composition of the National Assembly vs. Senate and the hierarchy of Kenyan courts."
            )
        )
    )

    val flashcards: List<FlashcardItem> = listOf(
        FlashcardItem(
            id = "fc_f3_1",
            chapterId = "f3_ch1",
            formLevel = FormLevel.FORM_THREE,
            front = "What was the Principle of Effective Occupation from the 1884–1885 Berlin Conference?",
            back = "A European power claiming an African territory had to notify rival powers and establish actual administrative control, policing, and governance on the ground.",
            hint = "Chaired by Otto von Bismarck"
        ),
        FlashcardItem(
            id = "fc_f3_2",
            chapterId = "f3_ch1",
            formLevel = FormLevel.FORM_THREE,
            front = "Why did the Nandi resist British rule for 11 years (1895–1906)?",
            back = "Strong military organization (age-set system), mountainous forested terrain, inspired leadership by Orkoiyot Koitalel arap Samoei, and abundant food supplies.",
            hint = "Think geography + Orkoiyot prophecy"
        ),
        FlashcardItem(
            id = "fc_f3_3",
            chapterId = "f3_ch2",
            formLevel = FormLevel.FORM_THREE,
            front = "What was the main declaration of the Devonshire White Paper of 1923?",
            back = "Kenya was declared primarily an African country, and whenever the interests of Africans clashed with immigrant races, African interests must be paramount.",
            hint = "Settled disputes between White settlers and Indians"
        ),
        FlashcardItem(
            id = "fc_f3_4",
            chapterId = "f3_ch3",
            formLevel = FormLevel.FORM_THREE,
            front = "Name the Four Communes of Senegal where French Assimilation was practiced.",
            back = "Dakar, Saint-Louis, Rufisque, and Goree Island.",
            hint = "Coastal urban centres in Senegal"
        ),
        FlashcardItem(
            id = "fc_f3_5",
            chapterId = "f3_ch4",
            formLevel = FormLevel.FORM_THREE,
            front = "What was the Kipande system introduced in 1920?",
            back = "A mandatory identity registration pass worn in a metal case by adult African men, recording employer details and fingerprints to prevent desertion from settler farms.",
            hint = "Native Registration Ordinance"
        ),
        FlashcardItem(
            id = "fc_f3_6",
            chapterId = "f3_ch5",
            formLevel = FormLevel.FORM_THREE,
            front = "Who were the Kapenguria Six arrested on 20 October 1952?",
            back = "Jomo Kenyatta, Bildad Kaggia, Fred Kubai, Kung'u Karumba, Paul Ngei, and Achieng' Oneko.",
            hint = "Arrested at the start of the State of Emergency"
        ),
        FlashcardItem(
            id = "fc_f3_7",
            chapterId = "f3_ch6",
            formLevel = FormLevel.FORM_THREE,
            front = "Which political party led Ghana to independence in 1957 and under whose leadership?",
            back = "The Convention People's Party (CPP), founded and led by Kwame Nkrumah in 1949.",
            hint = "Used 'Positive Action' campaigns"
        ),
        FlashcardItem(
            id = "fc_f3_8",
            chapterId = "f3_ch8",
            formLevel = FormLevel.FORM_THREE,
            front = "Distinguish between the National Assembly and the Senate in Kenya's Parliament.",
            back = "The National Assembly represents constituencies, handles money bills, and oversees national state organs. The Senate represents counties, protects county interests, and participates in impeachment trials.",
            hint = "Bicameral legislature under the 2010 Constitution"
        )
    )

    val quizzes: List<QuizQuestion> = listOf(
        QuizQuestion(
            id = "q_f3_1",
            chapterId = "f3_ch1",
            formLevel = FormLevel.FORM_THREE,
            question = "Which treaty or conference formalized the rules for partitioning Africa among European powers?",
            options = listOf(
                "Treaty of Versailles (1919)",
                "Berlin Conference (1884–1885)",
                "Lancaster House Conference (1960)",
                "Heligoland Treaty (1890)"
            ),
            correctIndex = 1,
            explanation = "German Chancellor Otto von Bismarck convened the Berlin Conference (1884–1885) to establish peaceful rules such as Effective Occupation."
        ),
        QuizQuestion(
            id = "q_f3_2",
            chapterId = "f3_ch1",
            formLevel = FormLevel.FORM_THREE,
            question = "Which Kenyan community leader collaborated with the British mainly to secure firearms and protection against neighbouring rivals?",
            options = listOf(
                "Koitalel arap Samoei",
                "Mekatilili wa Menza",
                "Nabongo Mumia of Wanga",
                "Waiyaki wa Hinga"
            ),
            correctIndex = 2,
            explanation = "Nabongo Mumia of the Wanga Kingdom collaborated with the British to consolidate his authority and gain protection against the Bukusu and Luo."
        ),
        QuizQuestion(
            id = "q_f3_3",
            chapterId = "f3_ch2",
            formLevel = FormLevel.FORM_THREE,
            question = "What was the primary reason Britain took over administration from IBEACO in 1895?",
            options = listOf(
                "The company completed the Uganda Railway ahead of schedule",
                "IBEACO ran out of capital due to high administrative and military costs",
                "African chiefs petitioned Queen Victoria directly",
                "Germany invaded Mombasa in 1894"
            ),
            correctIndex = 1,
            explanation = "IBEACO lacked sufficient funds, faced local resistance, and struggled with poor transport across vast territory, forcing Britain to declare a Protectorate."
        ),
        QuizQuestion(
            id = "q_f3_4",
            chapterId = "f3_ch3",
            formLevel = FormLevel.FORM_THREE,
            question = "Why did British Indirect Rule succeed more smoothly in Northern Nigeria than in Southern Nigeria or parts of Kenya?",
            options = listOf(
                "Northern Nigeria had a centralized Emirate system with existing taxation",
                "There were no European missionaries in Northern Nigeria",
                "Northern Nigeria had already adopted French civil law",
                "The British deployed larger standing armies in Sokoto"
            ),
            correctIndex = 0,
            explanation = "The Sokoto Caliphate already possessed centralized Emirs, Islamic courts, and tax collection machinery that Lugard could easily co-opt."
        ),
        QuizQuestion(
            id = "q_f3_5",
            chapterId = "f3_ch4",
            formLevel = FormLevel.FORM_THREE,
            question = "Which 1954 agricultural reform allowed Kenyan African farmers to grow cash crops and obtain land title deeds?",
            options = listOf(
                "Beecher Report",
                "Devonshire White Paper",
                "Swynnerton Plan",
                "Carter Land Commission"
            ),
            correctIndex = 2,
            explanation = "The Swynnerton Plan (1954) aimed to create a prosperous African middle class of smallholder cash-crop farmers through land consolidation and title deeds."
        ),
        QuizQuestion(
            id = "q_f3_6",
            chapterId = "f3_ch5",
            formLevel = FormLevel.FORM_THREE,
            question = "What was the core ideological disagreement between KANU and KADU prior to Kenya's independence?",
            options = listOf(
                "Whether to adopt French or English as the official language",
                "Unitary central government (KANU) versus regionalism/Majimbo (KADU)",
                "Immediate war with Uganda versus peaceful trade",
                "Monarchy versus military dictatorship"
            ),
            correctIndex = 1,
            explanation = "KANU advocated a strong central unitary government, while KADU demanded Majimbo (regional federalism) to safeguard minority communities' interests."
        ),
        QuizQuestion(
            id = "q_f3_7",
            chapterId = "f3_ch6",
            formLevel = FormLevel.FORM_THREE,
            question = "Which liberation movement led Mozambique to independence from Portugal in 1975?",
            options = listOf(
                "ZANU-PF",
                "ANC",
                "FRELIMO",
                "SWAPO"
            ),
            correctIndex = 2,
            explanation = "FRELIMO (Front for the Liberation of Mozambique), founded by Eduardo Mondlane and later led by Samora Machel, waged a successful guerrilla war."
        ),
        QuizQuestion(
            id = "q_f3_8",
            chapterId = "f3_ch7",
            formLevel = FormLevel.FORM_THREE,
            question = "For what achievement did Prof. Wangari Maathai win the 2004 Nobel Peace Prize?",
            options = listOf(
                "Drafting the 2010 Constitution",
                "Leading the Green Belt Movement for environmental conservation, democracy, and peace",
                "Organizing the 1959 Kennedy Student Airlifts",
                "Serving as Kenya's first female Chief Justice"
            ),
            correctIndex = 1,
            explanation = "Wangari Maathai founded the Green Belt Movement in 1977, linking tree planting and environmental protection with women's empowerment and democracy."
        ),
        QuizQuestion(
            id = "q_f3_9",
            chapterId = "f3_ch8",
            formLevel = FormLevel.FORM_THREE,
            question = "Which is the highest court in the Republic of Kenya?",
            options = listOf(
                "High Court",
                "Court of Appeal",
                "Supreme Court",
                "Employment and Labour Relations Court"
            ),
            correctIndex = 2,
            explanation = "The Supreme Court, headed by the Chief Justice, is the apex court with exclusive jurisdiction over presidential election petitions and constitutional appeals."
        )
    )

    val timelineEvents: List<TimelineEvent> = listOf(
        TimelineEvent("tl_f3_1", "1884–1885", 1884, "Berlin Conference", "European powers establish rules for partitioning Africa under Otto von Bismarck.", FormLevel.FORM_THREE, "f3_ch1"),
        TimelineEvent("tl_f3_2", "1895", 1895, "East Africa Protectorate Declared", "British Crown takes over from the bankrupt IBEACO and begins Nandi confrontation.", FormLevel.FORM_THREE, "f3_ch2"),
        TimelineEvent("tl_f3_3", "1896–1901", 1896, "Uganda Railway Construction", "Railway built from Mombasa to Kisumu, reshaping settlement and urban growth.", FormLevel.FORM_THREE, "f3_ch2"),
        TimelineEvent("tl_f3_4", "1923", 1923, "Devonshire White Paper", "British government affirms African paramountcy in Kenya.", FormLevel.FORM_THREE, "f3_ch2"),
        TimelineEvent("tl_f3_5", "1945", 1945, "Manchester Pan-African Congress", "African nationalists including Nkrumah and Kenyatta demand immediate decolonization.", FormLevel.FORM_THREE, "f3_ch6"),
        TimelineEvent("tl_f3_6", "1952", 1952, "State of Emergency & Mau Mau", "Governor Baring declares emergency and arrests the Kapenguria Six.", FormLevel.FORM_THREE, "f3_ch5"),
        TimelineEvent("tl_f3_7", "1957", 1957, "Ghana Gains Independence", "Kwame Nkrumah leads Ghana to become the first independent sub-Saharan colony.", FormLevel.FORM_THREE, "f3_ch6"),
        TimelineEvent("tl_f3_8", "1963", 1963, "Kenya Independence (Jamhuri)", "Kenya attains internal self-rule on June 1 and full independence on December 12.", FormLevel.FORM_THREE, "f3_ch5")
    )
}
