package com.example.emergencyhelp_india.data.repository

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class StdLocationEntry(
    val name: String,
    val state: String,
    val stdCode: String,
    val lat: Double = 0.0,
    val lng: Double = 0.0
)

object IndiaStdCodeRepository {

    private val entries: List<StdLocationEntry> = listOf(
        // Delhi (NCT)
        StdLocationEntry("New Delhi", "Delhi (NCT)", "011", 28.6139, 77.2090),
        StdLocationEntry("Delhi", "Delhi (NCT)", "011", 28.7041, 77.1025),
        StdLocationEntry("Central Delhi", "Delhi (NCT)", "011"),
        StdLocationEntry("South Delhi", "Delhi (NCT)", "011"),
        StdLocationEntry("North Delhi", "Delhi (NCT)", "011"),
        StdLocationEntry("East Delhi", "Delhi (NCT)", "011"),
        StdLocationEntry("West Delhi", "Delhi (NCT)", "011"),
        StdLocationEntry("North West Delhi", "Delhi (NCT)", "011"),
        StdLocationEntry("North East Delhi", "Delhi (NCT)", "011"),
        StdLocationEntry("South West Delhi", "Delhi (NCT)", "011"),
        StdLocationEntry("South East Delhi", "Delhi (NCT)", "011"),
        StdLocationEntry("Shahdara", "Delhi (NCT)", "011"),

        // Andhra Pradesh
        StdLocationEntry("Visakhapatnam", "Andhra Pradesh", "0891", 17.6868, 83.2185),
        StdLocationEntry("Vijayawada", "Andhra Pradesh", "0866", 16.5062, 80.6480),
        StdLocationEntry("NTR", "Andhra Pradesh", "0866"),
        StdLocationEntry("Guntur", "Andhra Pradesh", "0863", 16.3067, 80.4365),
        StdLocationEntry("Tirupati", "Andhra Pradesh", "0877", 13.6288, 79.4192),
        StdLocationEntry("Nellore", "Andhra Pradesh", "0861", 14.4426, 79.9865),
        StdLocationEntry("Kurnool", "Andhra Pradesh", "08518", 15.8281, 78.0373),
        StdLocationEntry("Rajahmundry", "Andhra Pradesh", "0883", 17.0005, 81.8040),
        StdLocationEntry("East Godavari", "Andhra Pradesh", "0883"),
        StdLocationEntry("Kakinada", "Andhra Pradesh", "0884", 16.9891, 82.2475),
        StdLocationEntry("Eluru", "Andhra Pradesh", "08812", 16.7107, 81.0952),
        StdLocationEntry("Anantapur", "Andhra Pradesh", "08554", 14.6819, 77.6006),
        StdLocationEntry("Kadapa", "Andhra Pradesh", "08562", 14.4673, 78.8242),
        StdLocationEntry("YSR Kadapa", "Andhra Pradesh", "08562"),
        StdLocationEntry("Ongole", "Andhra Pradesh", "08592", 15.5057, 80.0499),
        StdLocationEntry("Prakasam", "Andhra Pradesh", "08592"),
        StdLocationEntry("Vizianagaram", "Andhra Pradesh", "08922", 18.1067, 83.3956),
        StdLocationEntry("Srikakulam", "Andhra Pradesh", "08942", 18.2949, 83.8938),
        StdLocationEntry("Machilipatnam", "Andhra Pradesh", "08672", 16.1875, 81.1389),
        StdLocationEntry("Krishna", "Andhra Pradesh", "08672", 16.5340, 81.5190),
        StdLocationEntry("Chittoor", "Andhra Pradesh", "08572"),
        StdLocationEntry("Nandyal", "Andhra Pradesh", "08514"),
        StdLocationEntry("Amalapuram", "Andhra Pradesh", "08856"),
        StdLocationEntry("Konaseema", "Andhra Pradesh", "08856"),
        StdLocationEntry("Bhimavaram", "Andhra Pradesh", "08816"),
        StdLocationEntry("West Godavari", "Andhra Pradesh", "08816"),
        StdLocationEntry("Narasaraopet", "Andhra Pradesh", "08647"),
        StdLocationEntry("Palnadu", "Andhra Pradesh", "08647"),
        StdLocationEntry("Tenali", "Andhra Pradesh", "08644"),
        StdLocationEntry("Tadepalligudem", "Andhra Pradesh", "08818"),
        StdLocationEntry("Proddatur", "Andhra Pradesh", "08564"),
        StdLocationEntry("Hindupur", "Andhra Pradesh", "08556"),
        StdLocationEntry("Gudivada", "Andhra Pradesh", "08674"),
        StdLocationEntry("Adoni", "Andhra Pradesh", "08512"),
        StdLocationEntry("Madanapalle", "Andhra Pradesh", "08571"),
        StdLocationEntry("Anakapalli", "Andhra Pradesh", "08924"),
        StdLocationEntry("Bapatla", "Andhra Pradesh", "08643"),
        StdLocationEntry("Parvathipuram", "Andhra Pradesh", "08963"),
        StdLocationEntry("Rayachoti", "Andhra Pradesh", "08561"),
        StdLocationEntry("Annamayya", "Andhra Pradesh", "08561"),
        StdLocationEntry("Paderu", "Andhra Pradesh", "08935"),

        // Telangana
        StdLocationEntry("Hyderabad", "Telangana", "040", 17.3850, 78.4867),
        StdLocationEntry("Rangareddy", "Telangana", "040"),
        StdLocationEntry("Medchal-Malkajgiri", "Telangana", "040"),
        StdLocationEntry("Secunderabad", "Telangana", "040"),
        StdLocationEntry("Warangal", "Telangana", "0870", 17.9689, 79.5941),
        StdLocationEntry("Hanamkonda", "Telangana", "0870"),
        StdLocationEntry("Nizamabad", "Telangana", "08462", 18.6725, 78.0941),
        StdLocationEntry("Karimnagar", "Telangana", "0878", 18.4386, 79.1288),
        StdLocationEntry("Khammam", "Telangana", "08742", 17.2473, 80.1514),
        StdLocationEntry("Ramagundam", "Telangana", "08728"),
        StdLocationEntry("Peddapalli", "Telangana", "08728"),
        StdLocationEntry("Mahbubnagar", "Telangana", "08542", 16.7488, 78.0035),
        StdLocationEntry("Nalgonda", "Telangana", "08682", 17.0575, 79.2684),
        StdLocationEntry("Adilabad", "Telangana", "08732", 19.6641, 78.5320),
        StdLocationEntry("Suryapet", "Telangana", "08684"),
        StdLocationEntry("Siddipet", "Telangana", "08457"),
        StdLocationEntry("Jagtial", "Telangana", "08724"),
        StdLocationEntry("Mancherial", "Telangana", "08736"),
        StdLocationEntry("Kothagudem", "Telangana", "08744"),
        StdLocationEntry("Bhadradri Kothagudem", "Telangana", "08744"),
        StdLocationEntry("Sangareddy", "Telangana", "08455"),
        StdLocationEntry("Medak", "Telangana", "08452"),
        StdLocationEntry("Vikarabad", "Telangana", "08416"),
        StdLocationEntry("Kamareddy", "Telangana", "08468"),
        StdLocationEntry("Wanaparthy", "Telangana", "08545"),
        StdLocationEntry("Nagarkurnool", "Telangana", "08540"),
        StdLocationEntry("Yadadri Bhuvanagiri", "Telangana", "08685"),
        StdLocationEntry("Jangaon", "Telangana", "08716"),
        StdLocationEntry("Mahabubabad", "Telangana", "08719"),
        StdLocationEntry("Nirmal", "Telangana", "08734"),

        // Maharashtra
        StdLocationEntry("Mumbai", "Maharashtra", "022", 19.0760, 72.8777),
        StdLocationEntry("Mumbai Suburban", "Maharashtra", "022"),
        StdLocationEntry("Mumbai City", "Maharashtra", "022"),
        StdLocationEntry("Thane", "Maharashtra", "022", 19.2183, 72.9781),
        StdLocationEntry("Navi Mumbai", "Maharashtra", "022"),
        StdLocationEntry("Pune", "Maharashtra", "020", 18.5204, 73.8567),
        StdLocationEntry("Nagpur", "Maharashtra", "0712", 21.1458, 79.0882),
        StdLocationEntry("Nashik", "Maharashtra", "0253", 19.9975, 73.7898),
        StdLocationEntry("Aurangabad", "Maharashtra", "0240", 19.8762, 75.3433),
        StdLocationEntry("Chhatrapati Sambhajinagar", "Maharashtra", "0240"),
        StdLocationEntry("Solapur", "Maharashtra", "0217", 17.6599, 75.9064),
        StdLocationEntry("Kolhapur", "Maharashtra", "0231", 16.7050, 74.2433),
        StdLocationEntry("Amravati", "Maharashtra", "0721", 20.9374, 77.7796),
        StdLocationEntry("Kalyan", "Maharashtra", "0251"),
        StdLocationEntry("Palghar", "Maharashtra", "02525"),
        StdLocationEntry("Sangli", "Maharashtra", "0233"),
        StdLocationEntry("Jalgaon", "Maharashtra", "0257", 21.0077, 75.5626),
        StdLocationEntry("Akola", "Maharashtra", "0724"),
        StdLocationEntry("Latur", "Maharashtra", "02382"),
        StdLocationEntry("Dhule", "Maharashtra", "02562"),
        StdLocationEntry("Ahmednagar", "Maharashtra", "0241"),
        StdLocationEntry("Ahilyanagar", "Maharashtra", "0241"),
        StdLocationEntry("Chandrapur", "Maharashtra", "07172"),
        StdLocationEntry("Parbhani", "Maharashtra", "02452"),
        StdLocationEntry("Jalna", "Maharashtra", "02482"),
        StdLocationEntry("Nanded", "Maharashtra", "02462", 19.1383, 77.3210),
        StdLocationEntry("Satara", "Maharashtra", "02162"),
        StdLocationEntry("Beed", "Maharashtra", "02442"),
        StdLocationEntry("Yavatmal", "Maharashtra", "07232"),
        StdLocationEntry("Wardha", "Maharashtra", "07152"),
        StdLocationEntry("Gondia", "Maharashtra", "07182"),
        StdLocationEntry("Osmanabad", "Maharashtra", "02472"),
        StdLocationEntry("Dharashiv", "Maharashtra", "02472"),
        StdLocationEntry("Ratnagiri", "Maharashtra", "02352"),
        StdLocationEntry("Sindhudurg", "Maharashtra", "02362"),
        StdLocationEntry("Raigad", "Maharashtra", "02141"),
        StdLocationEntry("Buldhana", "Maharashtra", "07262"),
        StdLocationEntry("Washim", "Maharashtra", "07252"),
        StdLocationEntry("Hingoli", "Maharashtra", "02456"),
        StdLocationEntry("Gadchiroli", "Maharashtra", "07132"),
        StdLocationEntry("Bhandara", "Maharashtra", "07184"),
        StdLocationEntry("Nandurbar", "Maharashtra", "02564"),

        // Karnataka
        StdLocationEntry("Bengaluru", "Karnataka", "080", 12.9716, 77.5946),
        StdLocationEntry("Bengaluru Urban", "Karnataka", "080"),
        StdLocationEntry("Bengaluru Rural", "Karnataka", "080"),
        StdLocationEntry("Bangalore", "Karnataka", "080"),
        StdLocationEntry("Mysuru", "Karnataka", "0821", 12.2958, 76.6394),
        StdLocationEntry("Mysore", "Karnataka", "0821"),
        StdLocationEntry("Hubballi", "Karnataka", "0836", 15.3647, 75.1240),
        StdLocationEntry("Dharwad", "Karnataka", "0836"),
        StdLocationEntry("Mangaluru", "Karnataka", "0824", 12.9141, 74.8560),
        StdLocationEntry("Dakshina Kannada", "Karnataka", "0824"),
        StdLocationEntry("Belagavi", "Karnataka", "0831", 15.8497, 74.4977),
        StdLocationEntry("Belgaum", "Karnataka", "0831"),
        StdLocationEntry("Kalaburagi", "Karnataka", "08472", 17.3297, 76.8343),
        StdLocationEntry("Gulbarga", "Karnataka", "08472"),
        StdLocationEntry("Davanagere", "Karnataka", "08192"),
        StdLocationEntry("Ballari", "Karnataka", "08392", 15.1394, 76.9214),
        StdLocationEntry("Vijayapura", "Karnataka", "08352"),
        StdLocationEntry("Shivamogga", "Karnataka", "08182", 13.9299, 75.5681),
        StdLocationEntry("Tumakuru", "Karnataka", "0816"),
        StdLocationEntry("Raichur", "Karnataka", "08532"),
        StdLocationEntry("Bidar", "Karnataka", "08482"),
        StdLocationEntry("Udupi", "Karnataka", "0820"),
        StdLocationEntry("Hassan", "Karnataka", "08172"),
        StdLocationEntry("Mandya", "Karnataka", "08232"),
        StdLocationEntry("Kolar", "Karnataka", "08152"),
        StdLocationEntry("Chitradurga", "Karnataka", "08194"),
        StdLocationEntry("Chikkamagaluru", "Karnataka", "08262"),
        StdLocationEntry("Bagalkot", "Karnataka", "08354"),
        StdLocationEntry("Gadag", "Karnataka", "08372"),
        StdLocationEntry("Haveri", "Karnataka", "08375"),
        StdLocationEntry("Koppal", "Karnataka", "08539"),
        StdLocationEntry("Yadgir", "Karnataka", "08473"),
        StdLocationEntry("Chamarajanagar", "Karnataka", "08226"),
        StdLocationEntry("Kodagu", "Karnataka", "08272"),
        StdLocationEntry("Chikkaballapur", "Karnataka", "08156"),
        StdLocationEntry("Ramanagara", "Karnataka", "080"),
        StdLocationEntry("Uttara Kannada", "Karnataka", "08382"),
        StdLocationEntry("Vijayanagara", "Karnataka", "08394"),

        // Tamil Nadu
        StdLocationEntry("Chennai", "Tamil Nadu", "044", 13.0827, 80.2707),
        StdLocationEntry("Coimbatore", "Tamil Nadu", "0422", 11.0168, 76.9558),
        StdLocationEntry("Madurai", "Tamil Nadu", "0452", 9.9252, 78.1198),
        StdLocationEntry("Tiruchirappalli", "Tamil Nadu", "0431", 10.7905, 78.7047),
        StdLocationEntry("Salem", "Tamil Nadu", "0427", 11.6643, 78.1460),
        StdLocationEntry("Tirunelveli", "Tamil Nadu", "0462", 8.7139, 77.7567),
        StdLocationEntry("Erode", "Tamil Nadu", "0424"),
        StdLocationEntry("Vellore", "Tamil Nadu", "0416"),
        StdLocationEntry("Thoothukudi", "Tamil Nadu", "0461"),
        StdLocationEntry("Thanjavur", "Tamil Nadu", "04362"),
        StdLocationEntry("Dindigul", "Tamil Nadu", "0451"),
        StdLocationEntry("Tiruppur", "Tamil Nadu", "0421"),
        StdLocationEntry("Kanchipuram", "Tamil Nadu", "044"),
        StdLocationEntry("Chengalpattu", "Tamil Nadu", "044"),
        StdLocationEntry("Tiruvallur", "Tamil Nadu", "044"),
        StdLocationEntry("Kanniyakumari", "Tamil Nadu", "04652"),
        StdLocationEntry("Cuddalore", "Tamil Nadu", "04142"),
        StdLocationEntry("Karur", "Tamil Nadu", "04324"),
        StdLocationEntry("Virudhunagar", "Tamil Nadu", "04562"),
        StdLocationEntry("Krishnagiri", "Tamil Nadu", "04343"),
        StdLocationEntry("Hosur", "Tamil Nadu", "04344"),
        StdLocationEntry("Dharmapuri", "Tamil Nadu", "04342"),
        StdLocationEntry("Namakkal", "Tamil Nadu", "04286"),
        StdLocationEntry("Tiruvannamalai", "Tamil Nadu", "04175"),
        StdLocationEntry("Villupuram", "Tamil Nadu", "04146"),
        StdLocationEntry("Nagapattinam", "Tamil Nadu", "04365"),
        StdLocationEntry("Pudukkottai", "Tamil Nadu", "04322"),
        StdLocationEntry("Ramanathapuram", "Tamil Nadu", "04567"),
        StdLocationEntry("Sivaganga", "Tamil Nadu", "04575"),
        StdLocationEntry("Theni", "Tamil Nadu", "04546"),
        StdLocationEntry("Nilgiris", "Tamil Nadu", "0423"),
        StdLocationEntry("Ariyalur", "Tamil Nadu", "04329"),
        StdLocationEntry("Perambalur", "Tamil Nadu", "04328"),
        StdLocationEntry("Tiruvarur", "Tamil Nadu", "04366"),
        StdLocationEntry("Tenkasi", "Tamil Nadu", "04633"),

        // Kerala
        StdLocationEntry("Thiruvananthapuram", "Kerala", "0471", 8.5241, 76.9366),
        StdLocationEntry("Kochi", "Kerala", "0484", 9.9312, 76.2673),
        StdLocationEntry("Ernakulam", "Kerala", "0484"),
        StdLocationEntry("Kozhikode", "Kerala", "0495", 11.2588, 75.7804),
        StdLocationEntry("Thrissur", "Kerala", "0487", 10.5276, 76.2144),
        StdLocationEntry("Kollam", "Kerala", "0474"),
        StdLocationEntry("Kannur", "Kerala", "0497", 11.8745, 75.3704),
        StdLocationEntry("Alappuzha", "Kerala", "0477"),
        StdLocationEntry("Kottayam", "Kerala", "0481"),
        StdLocationEntry("Palakkad", "Kerala", "0491"),
        StdLocationEntry("Malappuram", "Kerala", "0483"),
        StdLocationEntry("Pathanamthitta", "Kerala", "0468"),
        StdLocationEntry("Idukki", "Kerala", "04862"),
        StdLocationEntry("Wayanad", "Kerala", "04936"),
        StdLocationEntry("Kasaragod", "Kerala", "04994"),

        // Gujarat
        StdLocationEntry("Ahmedabad", "Gujarat", "079", 23.0225, 72.5714),
        StdLocationEntry("Gandhinagar", "Gujarat", "079"),
        StdLocationEntry("Surat", "Gujarat", "0261", 21.1702, 72.8311),
        StdLocationEntry("Vadodara", "Gujarat", "0265", 22.3072, 73.1812),
        StdLocationEntry("Rajkot", "Gujarat", "0281", 22.3039, 70.8022),
        StdLocationEntry("Bhavnagar", "Gujarat", "0278", 21.7645, 72.1519),
        StdLocationEntry("Jamnagar", "Gujarat", "0288", 22.4707, 70.0577),
        StdLocationEntry("Junagadh", "Gujarat", "0285"),
        StdLocationEntry("Anand", "Gujarat", "02692"),
        StdLocationEntry("Kheda", "Gujarat", "0268"),
        StdLocationEntry("Bharuch", "Gujarat", "02642"),
        StdLocationEntry("Valsad", "Gujarat", "02632"),
        StdLocationEntry("Navsari", "Gujarat", "02637"),
        StdLocationEntry("Mehsana", "Gujarat", "02762"),
        StdLocationEntry("Morbi", "Gujarat", "02822"),
        StdLocationEntry("Surendranagar", "Gujarat", "02752"),
        StdLocationEntry("Kachchh", "Gujarat", "02832", 23.2420, 69.6669),
        StdLocationEntry("Bhuj", "Gujarat", "02832"),
        StdLocationEntry("Porbandar", "Gujarat", "0286"),
        StdLocationEntry("Amreli", "Gujarat", "02792"),
        StdLocationEntry("Banaskantha", "Gujarat", "02742"),
        StdLocationEntry("Patan", "Gujarat", "02766"),
        StdLocationEntry("Sabarkantha", "Gujarat", "02772"),
        StdLocationEntry("Panchmahal", "Gujarat", "02672"),
        StdLocationEntry("Dahod", "Gujarat", "02673"),
        StdLocationEntry("Gir Somnath", "Gujarat", "02876"),
        StdLocationEntry("Botad", "Gujarat", "02849"),

        // West Bengal
        StdLocationEntry("Kolkata", "West Bengal", "033", 22.5726, 88.3639),
        StdLocationEntry("Howrah", "West Bengal", "033"),
        StdLocationEntry("North 24 Parganas", "West Bengal", "033"),
        StdLocationEntry("South 24 Parganas", "West Bengal", "033"),
        StdLocationEntry("Hooghly", "West Bengal", "033"),
        StdLocationEntry("Siliguri", "West Bengal", "0353", 26.7271, 88.3953),
        StdLocationEntry("Darjeeling", "West Bengal", "0354"),
        StdLocationEntry("Asansol", "West Bengal", "0341", 23.6739, 86.9524),
        StdLocationEntry("Paschim Bardhaman", "West Bengal", "0341"),
        StdLocationEntry("Durgapur", "West Bengal", "0343"),
        StdLocationEntry("Purba Bardhaman", "West Bengal", "0342"),
        StdLocationEntry("Malda", "West Bengal", "03512", 25.0108, 88.1411),
        StdLocationEntry("Murshidabad", "West Bengal", "03482"),
        StdLocationEntry("Paschim Medinipur", "West Bengal", "03222"),
        StdLocationEntry("Purba Medinipur", "West Bengal", "03228"),
        StdLocationEntry("Nadia", "West Bengal", "03472"),
        StdLocationEntry("Bankura", "West Bengal", "03242"),
        StdLocationEntry("Purulia", "West Bengal", "03252"),
        StdLocationEntry("Birbhum", "West Bengal", "03462"),
        StdLocationEntry("Jalpaiguri", "West Bengal", "03561"),
        StdLocationEntry("Cooch Behar", "West Bengal", "03582"),
        StdLocationEntry("Alipurduar", "West Bengal", "03564"),
        StdLocationEntry("Kalimpong", "West Bengal", "03552"),
        StdLocationEntry("Uttar Dinajpur", "West Bengal", "03523"),
        StdLocationEntry("Dakshin Dinajpur", "West Bengal", "03522"),
        StdLocationEntry("Jhargram", "West Bengal", "03221"),

        // Uttar Pradesh
        StdLocationEntry("Lucknow", "Uttar Pradesh", "0522", 26.8467, 80.9462),
        StdLocationEntry("Kanpur", "Uttar Pradesh", "0512", 26.4499, 80.3319),
        StdLocationEntry("Kanpur Nagar", "Uttar Pradesh", "0512"),
        StdLocationEntry("Ghaziabad", "Uttar Pradesh", "0120"),
        StdLocationEntry("Noida", "Uttar Pradesh", "0120", 28.5355, 77.3910),
        StdLocationEntry("Gautam Buddha Nagar", "Uttar Pradesh", "0120"),
        StdLocationEntry("Agra", "Uttar Pradesh", "0562", 27.1767, 78.0081),
        StdLocationEntry("Varanasi", "Uttar Pradesh", "0542", 25.3176, 82.9739),
        StdLocationEntry("Meerut", "Uttar Pradesh", "0121", 28.9845, 77.7064),
        StdLocationEntry("Prayagraj", "Uttar Pradesh", "0532", 25.4358, 81.8463),
        StdLocationEntry("Allahabad", "Uttar Pradesh", "0532"),
        StdLocationEntry("Bareilly", "Uttar Pradesh", "0581", 28.3670, 79.4304),
        StdLocationEntry("Aligarh", "Uttar Pradesh", "0571"),
        StdLocationEntry("Moradabad", "Uttar Pradesh", "0591"),
        StdLocationEntry("Saharanpur", "Uttar Pradesh", "0132"),
        StdLocationEntry("Gorakhpur", "Uttar Pradesh", "0551", 26.7606, 83.3732),
        StdLocationEntry("Jhansi", "Uttar Pradesh", "0510", 25.4484, 78.5685),
        StdLocationEntry("Muzaffarnagar", "Uttar Pradesh", "0131"),
        StdLocationEntry("Mathura", "Uttar Pradesh", "0565"),
        StdLocationEntry("Ayodhya", "Uttar Pradesh", "05278"),
        StdLocationEntry("Rampur", "Uttar Pradesh", "0595"),
        StdLocationEntry("Shahjahanpur", "Uttar Pradesh", "05842"),
        StdLocationEntry("Firozabad", "Uttar Pradesh", "05612"),
        StdLocationEntry("Etawah", "Uttar Pradesh", "05688"),
        StdLocationEntry("Mirzapur", "Uttar Pradesh", "05442"),
        StdLocationEntry("Bulandshahr", "Uttar Pradesh", "05732"),
        StdLocationEntry("Sitapur", "Uttar Pradesh", "05862"),
        StdLocationEntry("Bahraich", "Uttar Pradesh", "05252"),
        StdLocationEntry("Unnao", "Uttar Pradesh", "0515"),
        StdLocationEntry("Rae Bareli", "Uttar Pradesh", "0535"),
        StdLocationEntry("Sultanpur", "Uttar Pradesh", "05362"),
        StdLocationEntry("Azamgarh", "Uttar Pradesh", "05462"),
        StdLocationEntry("Jaunpur", "Uttar Pradesh", "05452"),
        StdLocationEntry("Basti", "Uttar Pradesh", "05542"),
        StdLocationEntry("Gonda", "Uttar Pradesh", "05262"),
        StdLocationEntry("Hardoi", "Uttar Pradesh", "05852"),
        StdLocationEntry("Lakhimpur Kheri", "Uttar Pradesh", "05872"),
        StdLocationEntry("Banda", "Uttar Pradesh", "05192"),
        StdLocationEntry("Fatehpur", "Uttar Pradesh", "05180"),
        StdLocationEntry("Ballia", "Uttar Pradesh", "05498"),
        StdLocationEntry("Deoria", "Uttar Pradesh", "05568"),
        StdLocationEntry("Bijnor", "Uttar Pradesh", "01342"),
        StdLocationEntry("Budaun", "Uttar Pradesh", "05832"),
        StdLocationEntry("Barabanki", "Uttar Pradesh", "05248"),
        StdLocationEntry("Pratapgarh", "Uttar Pradesh", "05342"),
        StdLocationEntry("Ghazipur", "Uttar Pradesh", "0548"),
        StdLocationEntry("Mau", "Uttar Pradesh", "0547"),
        StdLocationEntry("Sonbhadra", "Uttar Pradesh", "05444"),
        StdLocationEntry("Hapur", "Uttar Pradesh", "0122"),

        // Rajasthan
        StdLocationEntry("Jaipur", "Rajasthan", "0141", 26.9124, 75.7873),
        StdLocationEntry("Jodhpur", "Rajasthan", "0291", 26.2389, 73.0243),
        StdLocationEntry("Kota", "Rajasthan", "0744", 25.2138, 75.8648),
        StdLocationEntry("Bikaner", "Rajasthan", "0151", 28.0229, 73.3119),
        StdLocationEntry("Ajmer", "Rajasthan", "0145", 26.4499, 74.6399),
        StdLocationEntry("Udaipur", "Rajasthan", "0294", 24.5854, 73.7125),
        StdLocationEntry("Bhilwara", "Rajasthan", "01482"),
        StdLocationEntry("Alwar", "Rajasthan", "0144"),
        StdLocationEntry("Bharatpur", "Rajasthan", "05644"),
        StdLocationEntry("Sikar", "Rajasthan", "01572"),
        StdLocationEntry("Pali", "Rajasthan", "02932"),
        StdLocationEntry("Sri Ganganagar", "Rajasthan", "0154"),
        StdLocationEntry("Hanumangarh", "Rajasthan", "01552"),
        StdLocationEntry("Jhunjhunu", "Rajasthan", "01592"),
        StdLocationEntry("Churu", "Rajasthan", "01562"),
        StdLocationEntry("Nagaur", "Rajasthan", "01582"),
        StdLocationEntry("Barmer", "Rajasthan", "02982"),
        StdLocationEntry("Jaisalmer", "Rajasthan", "02992", 26.9157, 70.9083),
        StdLocationEntry("Jalore", "Rajasthan", "02973"),
        StdLocationEntry("Sirohi", "Rajasthan", "02972"),
        StdLocationEntry("Chittorgarh", "Rajasthan", "01472"),
        StdLocationEntry("Banswara", "Rajasthan", "02962"),
        StdLocationEntry("Dungarpur", "Rajasthan", "02964"),
        StdLocationEntry("Rajsamand", "Rajasthan", "02952"),
        StdLocationEntry("Bundi", "Rajasthan", "0747"),
        StdLocationEntry("Jhalawar", "Rajasthan", "07432"),
        StdLocationEntry("Tonk", "Rajasthan", "01432"),
        StdLocationEntry("Sawai Madhopur", "Rajasthan", "07462"),
        StdLocationEntry("Dausa", "Rajasthan", "01427"),
        StdLocationEntry("Dholpur", "Rajasthan", "05642"),

        // Madhya Pradesh
        StdLocationEntry("Bhopal", "Madhya Pradesh", "0755", 23.2599, 77.4126),
        StdLocationEntry("Indore", "Madhya Pradesh", "0731", 22.7196, 75.8577),
        StdLocationEntry("Jabalpur", "Madhya Pradesh", "0761", 23.1815, 79.9864),
        StdLocationEntry("Gwalior", "Madhya Pradesh", "0751", 26.2183, 78.1828),
        StdLocationEntry("Ujjain", "Madhya Pradesh", "0734"),
        StdLocationEntry("Sagar", "Madhya Pradesh", "07582"),
        StdLocationEntry("Dewas", "Madhya Pradesh", "07272"),
        StdLocationEntry("Satna", "Madhya Pradesh", "07672"),
        StdLocationEntry("Ratlam", "Madhya Pradesh", "07412"),
        StdLocationEntry("Rewa", "Madhya Pradesh", "07662", 24.5362, 81.3037),
        StdLocationEntry("Katni", "Madhya Pradesh", "07622"),
        StdLocationEntry("Singrauli", "Madhya Pradesh", "07805"),
        StdLocationEntry("Burhanpur", "Madhya Pradesh", "07325"),
        StdLocationEntry("Khandwa", "Madhya Pradesh", "0733"),
        StdLocationEntry("Chhindwara", "Madhya Pradesh", "07162"),
        StdLocationEntry("Guna", "Madhya Pradesh", "07542"),
        StdLocationEntry("Shivpuri", "Madhya Pradesh", "07492"),
        StdLocationEntry("Vidisha", "Madhya Pradesh", "07592"),
        StdLocationEntry("Chhatarpur", "Madhya Pradesh", "07682"),
        StdLocationEntry("Damoh", "Madhya Pradesh", "07812"),
        StdLocationEntry("Mandsaur", "Madhya Pradesh", "07422"),
        StdLocationEntry("Khargone", "Madhya Pradesh", "07282"),
        StdLocationEntry("Neemuch", "Madhya Pradesh", "07423"),
        StdLocationEntry("Dhar", "Madhya Pradesh", "07292"),
        StdLocationEntry("Narmadapuram", "Madhya Pradesh", "07574"),
        StdLocationEntry("Sehore", "Madhya Pradesh", "07562"),
        StdLocationEntry("Betul", "Madhya Pradesh", "07141"),
        StdLocationEntry("Seoni", "Madhya Pradesh", "07692"),
        StdLocationEntry("Morena", "Madhya Pradesh", "07532"),
        StdLocationEntry("Shahdol", "Madhya Pradesh", "07652"),
        StdLocationEntry("Balaghat", "Madhya Pradesh", "07632"),

        // Punjab & Chandigarh
        StdLocationEntry("Chandigarh", "Chandigarh", "0172", 30.7333, 76.7794),
        StdLocationEntry("Mohali", "Punjab", "0172"),
        StdLocationEntry("Sahibzada Ajit Singh Nagar", "Punjab", "0172"),
        StdLocationEntry("Ludhiana", "Punjab", "0161", 30.9010, 75.8573),
        StdLocationEntry("Amritsar", "Punjab", "0183", 31.6340, 74.8723),
        StdLocationEntry("Jalandhar", "Punjab", "0181", 31.3260, 75.5762),
        StdLocationEntry("Patiala", "Punjab", "0175", 30.3398, 76.3869),
        StdLocationEntry("Bathinda", "Punjab", "0164", 30.2110, 74.9455),
        StdLocationEntry("Hoshiarpur", "Punjab", "01882"),
        StdLocationEntry("Gurdaspur", "Punjab", "01874"),
        StdLocationEntry("Pathankot", "Punjab", "0186"),
        StdLocationEntry("Moga", "Punjab", "01636"),
        StdLocationEntry("Firozpur", "Punjab", "01632"),
        StdLocationEntry("Kapurthala", "Punjab", "01822"),
        StdLocationEntry("Sangrur", "Punjab", "01672"),
        StdLocationEntry("Barnala", "Punjab", "01679"),
        StdLocationEntry("Faridkot", "Punjab", "01639"),
        StdLocationEntry("Muktsar", "Punjab", "01633"),
        StdLocationEntry("Mansa", "Punjab", "01652"),
        StdLocationEntry("Rupnagar", "Punjab", "01881"),
        StdLocationEntry("Tarn Taran", "Punjab", "01852"),

        // Haryana
        StdLocationEntry("Gurugram", "Haryana", "0124", 28.4595, 77.0266),
        StdLocationEntry("Gurgaon", "Haryana", "0124"),
        StdLocationEntry("Faridabad", "Haryana", "0129", 28.4089, 77.3178),
        StdLocationEntry("Panipat", "Haryana", "0180"),
        StdLocationEntry("Ambala", "Haryana", "0171", 30.3782, 76.7767),
        StdLocationEntry("Yamunanagar", "Haryana", "01732"),
        StdLocationEntry("Rohtak", "Haryana", "01262"),
        StdLocationEntry("Hisar", "Haryana", "01662", 29.1492, 75.7217),
        StdLocationEntry("Karnal", "Haryana", "0184"),
        StdLocationEntry("Sonipat", "Haryana", "0130"),
        StdLocationEntry("Panchkula", "Haryana", "0172"),
        StdLocationEntry("Bhiwani", "Haryana", "01664"),
        StdLocationEntry("Sirsa", "Haryana", "01666"),
        StdLocationEntry("Jhajjar", "Haryana", "01251"),
        StdLocationEntry("Jind", "Haryana", "01681"),
        StdLocationEntry("Kurukshetra", "Haryana", "01744"),
        StdLocationEntry("Kaithal", "Haryana", "01746"),
        StdLocationEntry("Rewari", "Haryana", "01274"),
        StdLocationEntry("Palwal", "Haryana", "01275"),
        StdLocationEntry("Fatehabad", "Haryana", "01667"),
        StdLocationEntry("Mahendragarh", "Haryana", "01285"),

        // Bihar
        StdLocationEntry("Patna", "Bihar", "0612", 25.5941, 85.1376),
        StdLocationEntry("Gaya", "Bihar", "0631", 24.7914, 85.0002),
        StdLocationEntry("Bhagalpur", "Bihar", "0641", 25.2425, 86.9842),
        StdLocationEntry("Muzaffarpur", "Bihar", "0621", 26.1197, 85.3910),
        StdLocationEntry("Purnia", "Bihar", "06454", 25.7771, 87.4753),
        StdLocationEntry("Darbhanga", "Bihar", "06272"),
        StdLocationEntry("Nalanda", "Bihar", "06112"),
        StdLocationEntry("Bhojpur", "Bihar", "06182"),
        StdLocationEntry("Begusarai", "Bihar", "06243"),
        StdLocationEntry("Katihar", "Bihar", "06452"),
        StdLocationEntry("Munger", "Bihar", "06344"),
        StdLocationEntry("Saran", "Bihar", "06152"),
        StdLocationEntry("Saharsa", "Bihar", "06478"),
        StdLocationEntry("Rohtas", "Bihar", "06184"),
        StdLocationEntry("Vaishali", "Bihar", "06224"),
        StdLocationEntry("Siwan", "Bihar", "06154"),
        StdLocationEntry("East Champaran", "Bihar", "06252"),
        StdLocationEntry("West Champaran", "Bihar", "06254"),
        StdLocationEntry("Nawada", "Bihar", "06324"),
        StdLocationEntry("Buxar", "Bihar", "06183"),
        StdLocationEntry("Kishanganj", "Bihar", "06456"),
        StdLocationEntry("Sitamarhi", "Bihar", "06226"),
        StdLocationEntry("Jehanabad", "Bihar", "06114"),
        StdLocationEntry("Aurangabad", "Bihar", "06186"),
        StdLocationEntry("Samastipur", "Bihar", "06274"),
        StdLocationEntry("Madhubani", "Bihar", "06276"),

        // Odisha
        StdLocationEntry("Bhubaneswar", "Odisha", "0674", 20.2961, 85.8245),
        StdLocationEntry("Khordha", "Odisha", "0674"),
        StdLocationEntry("Cuttack", "Odisha", "0671", 20.4625, 85.8830),
        StdLocationEntry("Rourkela", "Odisha", "0661", 22.2604, 84.8536),
        StdLocationEntry("Sundargarh", "Odisha", "06622"),
        StdLocationEntry("Berhampur", "Odisha", "0680", 19.3150, 84.7941),
        StdLocationEntry("Ganjam", "Odisha", "0680"),
        StdLocationEntry("Sambalpur", "Odisha", "0663", 21.4669, 83.9812),
        StdLocationEntry("Puri", "Odisha", "06752"),
        StdLocationEntry("Balasore", "Odisha", "06782"),
        StdLocationEntry("Bhadrak", "Odisha", "06784"),
        StdLocationEntry("Mayurbhanj", "Odisha", "06792"),
        StdLocationEntry("Jharsuguda", "Odisha", "06645"),
        StdLocationEntry("Koraput", "Odisha", "06852", 18.8135, 82.7123),
        StdLocationEntry("Angul", "Odisha", "06764"),
        StdLocationEntry("Balangir", "Odisha", "06652"),
        StdLocationEntry("Bargarh", "Odisha", "06646"),
        StdLocationEntry("Dhenkanal", "Odisha", "06762"),
        StdLocationEntry("Jajpur", "Odisha", "06728"),
        StdLocationEntry("Kendrapara", "Odisha", "06727"),
        StdLocationEntry("Keonjhar", "Odisha", "06766"),
        StdLocationEntry("Rayagada", "Odisha", "06856"),
        StdLocationEntry("Kalahandi", "Odisha", "06670"),

        // Jharkhand
        StdLocationEntry("Ranchi", "Jharkhand", "0651", 23.3441, 85.3096),
        StdLocationEntry("Jamshedpur", "Jharkhand", "0657", 22.8046, 86.2029),
        StdLocationEntry("East Singhbhum", "Jharkhand", "0657"),
        StdLocationEntry("Dhanbad", "Jharkhand", "0326", 23.7957, 86.4304),
        StdLocationEntry("Bokaro", "Jharkhand", "06542"),
        StdLocationEntry("Deoghar", "Jharkhand", "06432"),
        StdLocationEntry("Hazaribagh", "Jharkhand", "06546"),
        StdLocationEntry("Giridih", "Jharkhand", "06532"),
        StdLocationEntry("Ramgarh", "Jharkhand", "06553"),
        StdLocationEntry("Palamu", "Jharkhand", "06562"),
        StdLocationEntry("West Singhbhum", "Jharkhand", "06582"),
        StdLocationEntry("Dumka", "Jharkhand", "06434"),

        // Chhattisgarh
        StdLocationEntry("Raipur", "Chhattisgarh", "0771", 21.2514, 81.6296),
        StdLocationEntry("Durg", "Chhattisgarh", "0788"),
        StdLocationEntry("Bhilai", "Chhattisgarh", "0788"),
        StdLocationEntry("Bilaspur", "Chhattisgarh", "07752", 22.0797, 82.1409),
        StdLocationEntry("Korba", "Chhattisgarh", "07759"),
        StdLocationEntry("Rajnandgaon", "Chhattisgarh", "07744"),
        StdLocationEntry("Raigarh", "Chhattisgarh", "07762"),
        StdLocationEntry("Bastar", "Chhattisgarh", "07782", 19.0748, 82.0080),
        StdLocationEntry("Surguja", "Chhattisgarh", "07774"),
        StdLocationEntry("Dhamtari", "Chhattisgarh", "07722"),
        StdLocationEntry("Mahasamund", "Chhattisgarh", "07723"),

        // Assam & North-East
        StdLocationEntry("Guwahati", "Assam", "0361", 26.1445, 91.7362),
        StdLocationEntry("Kamrup Metropolitan", "Assam", "0361"),
        StdLocationEntry("Silchar", "Assam", "03842", 24.8333, 92.7789),
        StdLocationEntry("Cachar", "Assam", "03842"),
        StdLocationEntry("Dibrugarh", "Assam", "0373", 27.4728, 94.9120),
        StdLocationEntry("Jorhat", "Assam", "0376"),
        StdLocationEntry("Nagaon", "Assam", "03672"),
        StdLocationEntry("Tinsukia", "Assam", "0374"),
        StdLocationEntry("Sonitpur", "Assam", "03712"),
        StdLocationEntry("Bongaigaon", "Assam", "03664"),
        StdLocationEntry("Dhubri", "Assam", "03662"),
        StdLocationEntry("Shillong", "Meghalaya", "0364", 25.5788, 91.8933),
        StdLocationEntry("East Khasi Hills", "Meghalaya", "0364"),
        StdLocationEntry("Tura", "Meghalaya", "03651"),
        StdLocationEntry("Agartala", "Tripura", "0381", 23.8315, 91.2868),
        StdLocationEntry("West Tripura", "Tripura", "0381"),
        StdLocationEntry("Imphal", "Manipur", "0385", 24.8170, 93.9368),
        StdLocationEntry("Imphal West", "Manipur", "0385"),
        StdLocationEntry("Imphal East", "Manipur", "0385"),
        StdLocationEntry("Kohima", "Nagaland", "0370", 25.6751, 94.1086),
        StdLocationEntry("Dimapur", "Nagaland", "03862"),
        StdLocationEntry("Aizawl", "Mizoram", "0389", 23.7271, 92.7176),
        StdLocationEntry("Itanagar", "Arunachal Pradesh", "0360", 27.0844, 93.6053),
        StdLocationEntry("Papum Pare", "Arunachal Pradesh", "0360"),
        StdLocationEntry("Gangtok", "Sikkim", "03592", 27.3314, 88.6138),

        // Uttarakhand & Himachal Pradesh
        StdLocationEntry("Dehradun", "Uttarakhand", "0135", 30.3165, 78.0322),
        StdLocationEntry("Haridwar", "Uttarakhand", "01334"),
        StdLocationEntry("Nainital", "Uttarakhand", "05942", 29.3919, 79.4542),
        StdLocationEntry("Haldwani", "Uttarakhand", "05946"),
        StdLocationEntry("Udham Singh Nagar", "Uttarakhand", "05944"),
        StdLocationEntry("Almora", "Uttarakhand", "05962"),
        StdLocationEntry("Pithoragarh", "Uttarakhand", "05964"),
        StdLocationEntry("Shimla", "Himachal Pradesh", "0177", 31.1048, 77.1734),
        StdLocationEntry("Kangra", "Himachal Pradesh", "01892", 32.0998, 76.2691),
        StdLocationEntry("Dharamshala", "Himachal Pradesh", "01892"),
        StdLocationEntry("Solan", "Himachal Pradesh", "01792"),
        StdLocationEntry("Mandi", "Himachal Pradesh", "01905"),
        StdLocationEntry("Kullu", "Himachal Pradesh", "01902"),
        StdLocationEntry("Hamirpur", "Himachal Pradesh", "01972"),
        StdLocationEntry("Una", "Himachal Pradesh", "01975"),
        StdLocationEntry("Chamba", "Himachal Pradesh", "01899"),
        StdLocationEntry("Sirmaur", "Himachal Pradesh", "01702"),

        // J&K & Ladakh
        StdLocationEntry("Srinagar", "Jammu & Kashmir", "0194", 34.0837, 74.7973),
        StdLocationEntry("Jammu", "Jammu & Kashmir", "0191", 32.7266, 74.8570),
        StdLocationEntry("Anantnag", "Jammu & Kashmir", "01932"),
        StdLocationEntry("Baramulla", "Jammu & Kashmir", "01952"),
        StdLocationEntry("Udhampur", "Jammu & Kashmir", "01992"),
        StdLocationEntry("Kathua", "Jammu & Kashmir", "01922"),
        StdLocationEntry("Leh", "Ladakh", "01982", 34.1526, 77.5771),
        StdLocationEntry("Kargil", "Ladakh", "01985", 34.5539, 76.1349),

        // Goa & Other UTs
        StdLocationEntry("North Goa", "Goa", "0832", 15.4909, 73.8278),
        StdLocationEntry("South Goa", "Goa", "0832", 15.2832, 73.9862),
        StdLocationEntry("Panaji", "Goa", "0832"),
        StdLocationEntry("Puducherry", "Puducherry", "0413", 11.9416, 79.8083),
        StdLocationEntry("Karaikal", "Puducherry", "04368"),
        StdLocationEntry("Port Blair", "Andaman & Nicobar Islands", "03192", 11.6234, 92.7265),
        StdLocationEntry("South Andaman", "Andaman & Nicobar Islands", "03192"),
        StdLocationEntry("Daman", "Dadra & Nagar Haveli and Daman & Diu", "0260", 20.3974, 72.8328),
        StdLocationEntry("Diu", "Dadra & Nagar Haveli and Daman & Diu", "02875"),
        StdLocationEntry("Silvassa", "Dadra & Nagar Haveli and Daman & Diu", "0260"),
        StdLocationEntry("Kavaratti", "Lakshadweep", "04896", 10.5593, 72.6358),
        StdLocationEntry("Lakshadweep", "Lakshadweep", "04896")
    )

    private val stateDefaultStd: Map<String, String> = mapOf(
        "Andhra Pradesh" to "0866",
        "Arunachal Pradesh" to "0360",
        "Assam" to "0361",
        "Bihar" to "0612",
        "Chhattisgarh" to "0771",
        "Goa" to "0832",
        "Gujarat" to "079",
        "Haryana" to "0172",
        "Himachal Pradesh" to "0177",
        "Jharkhand" to "0651",
        "Karnataka" to "080",
        "Kerala" to "0471",
        "Madhya Pradesh" to "0755",
        "Maharashtra" to "022",
        "Manipur" to "0385",
        "Meghalaya" to "0364",
        "Mizoram" to "0389",
        "Nagaland" to "0370",
        "Odisha" to "0674",
        "Punjab" to "0172",
        "Rajasthan" to "0141",
        "Sikkim" to "03592",
        "Tamil Nadu" to "044",
        "Telangana" to "040",
        "Tripura" to "0381",
        "Uttar Pradesh" to "0522",
        "Uttarakhand" to "0135",
        "West Bengal" to "033",
        "Andaman & Nicobar Islands" to "03192",
        "Chandigarh" to "0172",
        "Dadra & Nagar Haveli and Daman & Diu" to "0260",
        "Delhi (NCT)" to "011",
        "Jammu & Kashmir" to "0194",
        "Ladakh" to "01982",
        "Lakshadweep" to "04896",
        "Puducherry" to "0413"
    )

    fun normalizeStateName(rawState: String?): String {
        if (rawState.isNullOrBlank()) return ""
        val s = rawState.trim()
        return when {
            s.equals("Delhi", ignoreCase = true) || s.contains("NCT of Delhi", ignoreCase = true) -> "Delhi (NCT)"
            s.equals("Orissa", ignoreCase = true) -> "Odisha"
            s.equals("Pondicherry", ignoreCase = true) -> "Puducherry"
            s.equals("Uttaranchal", ignoreCase = true) -> "Uttarakhand"
            s.contains("Jammu", ignoreCase = true) && s.contains("Kashmir", ignoreCase = true) -> "Jammu & Kashmir"
            s.contains("Andaman", ignoreCase = true) -> "Andaman & Nicobar Islands"
            s.contains("Dadra", ignoreCase = true) || s.contains("Daman", ignoreCase = true) -> "Dadra & Nagar Haveli and Daman & Diu"
            else -> s
        }
    }

    fun cleanDistrictName(rawDistrict: String?): String {
        if (rawDistrict.isNullOrBlank()) return ""
        return rawDistrict
            .replace(Regex("\\s+District$", RegexOption.IGNORE_CASE), "")
            .replace(Regex("\\s+Division$", RegexOption.IGNORE_CASE), "")
            .trim()
    }

    fun findStdCode(city: String?, district: String?, state: String?): String? {
        val normState = normalizeStateName(state)
        val cleanDistrict = cleanDistrictName(district)
        val cleanCity = city?.trim().orEmpty()

        // 1. Try city match (more specific STD code)
        if (cleanCity.isNotEmpty()) {
            val cityMatch = entries.firstOrNull {
                it.name.equals(cleanCity, ignoreCase = true) &&
                    (normState.isEmpty() || it.state.equals(normState, ignoreCase = true))
            } ?: entries.firstOrNull {
                it.name.equals(cleanCity, ignoreCase = true)
            }
            if (cityMatch != null) return cityMatch.stdCode
        }

        // 2. Try exact district match
        if (cleanDistrict.isNotEmpty()) {
            val distMatch = entries.firstOrNull {
                it.name.equals(cleanDistrict, ignoreCase = true) &&
                    (normState.isEmpty() || it.state.equals(normState, ignoreCase = true))
            } ?: entries.firstOrNull {
                it.name.equals(cleanDistrict, ignoreCase = true)
            }
            if (distMatch != null) return distMatch.stdCode

            // 3. Try partial match on district
            val partialMatch = entries.firstOrNull {
                (cleanDistrict.contains(it.name, ignoreCase = true) || it.name.contains(cleanDistrict, ignoreCase = true)) &&
                    (normState.isEmpty() || it.state.equals(normState, ignoreCase = true))
            }
            if (partialMatch != null) return partialMatch.stdCode
        }

        // 4. Fallback to state primary STD code
        if (normState.isNotEmpty()) {
            return stateDefaultStd[normState]
        }

        return null
    }

    fun findNearestEntry(lat: Double, lng: Double): StdLocationEntry? {
        var best: StdLocationEntry? = null
        var bestDist = Double.MAX_VALUE
        for (entry in entries) {
            if (entry.lat == 0.0 && entry.lng == 0.0) continue
            val d = haversineKm(lat, lng, entry.lat, entry.lng)
            if (d < bestDist) {
                bestDist = d
                best = entry
            }
        }
        return best
    }

    private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        return r * 2 * atan2(sqrt(a), sqrt(1 - a))
    }
}
