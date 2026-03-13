package TestBase;

import org.apache.commons.lang3.RandomStringUtils;
import org.jspecify.annotations.NonNull;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.Platform;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.Date;
import java.util.Properties;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.Parameters;

/*Base Class sẽ chứa các method tái sử dụng (reusable methods) mà tất cả các test case đều cần.
Bây giờ bạn hãy nói xem: trong registration test case chúng ta có thể xóa phần này và đưa vào Base Class không?
Bởi vì hai method này cần cho mọi test case.
Tôi đã tách chúng ra rồi.
Xuống phía dưới, có 3 method dùng cho nhiều test case:
randomString()
randomNumber()
randomAlphaNumeric()
Vì vậy tôi xóa chúng khỏi đây và đặt vào Base Class.
Bây giờ lưu Base Class, rồi đóng lại.
Nhưng làm sao test case lấy được:
driver
các method đó?
Rất đơn giản: dùng extends BaseClass.
public class TC_001_AccountRegistrationTest extends BaseClass
Kết quả
Bây giờ test class rất sạch (clean):
Test class chỉ chứa test method, không có gì khác.
Còn:
setup() → nằm trong Base Class
tearDown() → nằm trong Base Class
các reusable methods → cũng nằm trong Base Class
Base Class sẽ là parent class của tất cả test classes.
Tại sao phải làm như vậy?
Mục tiêu chính là:
✅ Reusability (tái sử dụng code)
✅ Tránh duplication (trùng lặp code)
Ví dụ:
Test Case 1 cần:
setup()
tearDown()
Test Case 2 cũng cần:
setup()
tearDown()
Nếu mỗi test case đều viết lại thì bị lặp code.
Thay vào đó:
Trong Base Class ta viết:
setup()
tearDown()
Sau đó tất cả test case chỉ cần:
extends BaseClass
Là tự động có các method đó.
Kết luận
Trong tương lai nếu bạn thấy:
method nào dùng chung cho nhiều test case
➡️ Hãy đưa vào Base Class.*/

public class BaseClass {
    /*cái này của extend report: Bước cuối cùng, chúng ta cần đảm bảo WebDriver là static trong Base Class, bởi vì chúng ta tham chiếu đến cùng một thực thể driver (driver instance) trong tiện ích báo cáo Extent (Extent Report Utility). Hãy nhìn xem, nếu tôi quay lại lớp ExtentReportManager...
    Trong lớp này, chúng ta đang gọi phương thức captureScreen đúng không? Ở đây chúng ta gọi captureScreen và ta truyền vào cái gì? Ta truyền vào tên của file, tên của class, sau đó nó sẽ đi tới Base Class. Trong Base Class, nó sẽ gọi captureScreen và lấy cái tên đó.
    Nhưng bên trong phương thức này, chúng ta đang sử dụng cái driver này, đúng không? Chúng ta đang dùng driver này. Vậy nên về cơ bản, một driver sẽ được tạo ra ở đây (trong Base Class), nhưng từ ExtentReportManager, chúng ta lại đang tạo một đối tượng mới (new object). Bất cứ khi nào bạn tạo một đối tượng mới cho Base Class, chuyện gì sẽ xảy ra? Base Class sẽ có một đối tượng khác, và thậm chí đối tượng đó cũng có một driver mới, đúng không?
    Thấy chưa, giờ sẽ có hai driver được tạo ra. Đầu tiên, trong Base Class dù sao chúng ta cũng đã có một driver ở đây rồi, chúng ta đã tạo một thực thể driver ở đây. Bây giờ, trong ExtentReportManager, chúng ta lại tạo một đối tượng của Base Class, vậy bên trong đối tượng đó cũng có thêm một driver nữa, đúng không?
    Vì vậy, driver của Base Class và cái driver liên quan đến đối tượng (object) đó không phải là một, bởi vì ngay khi đối tượng của bạn được tạo ra, nó là riêng biệt. Vậy là có hai driver khác nhau ở đó, do đó sẽ có xung đột. Việc thực thi sẽ không diễn ra.
    Vậy chúng ta cần phải làm gì? Chúng ta cần đặt WebDriver là static. Khi đó, cùng một driver sẽ được tham chiếu trong đối tượng đó luôn. Bạn hiểu ý tôi chứ? Chúng ta cần làm WebDriver trở thành static.
    Tại sao chúng ta cần làm thế? Bởi vì Base Class dù sao cũng sẽ tạo ra một driver của chúng ta và nó được tham chiếu ở mọi nơi. Nhưng thêm vào đó, trong ExtentReportManager, cái đối tượng Base Class này cũng có driver riêng của nó vì chúng ta đã tạo ra một đối tượng (dùng lệnh new), chúng ta không truy cập trực tiếp cái driver từ Base Class. Vì vậy cái này sẽ có một driver khác. Nhưng nếu bạn có hai thực thể driver, chắc chắn sẽ có xung đột, việc thực thi sẽ không thành công.
    Vậy làm sao để chúng ta biến nó thành một biến chung (common variable) giữa nhiều đối tượng khác nhau? Nếu bạn muốn biến nó thành biến chung, cách duy nhất chúng ta có thể làm là đặt biến đó là static. Trong các bài học Java chúng ta đã thảo luận điều đó rồi. Vì vậy, tôi nên đặt cái này là static.
    Okay, đây là bước cuối cùng. Tốt lắm, hoàn hảo. Vậy là tất cả các bước chúng ta đã thực thi thành công. Xong!*/
    //public static WebDriver driver;
    public WebDriver driver; //không để driver là static vì để static nó là biến chung thì khi chạy kiểm thử song song trình duyệt sẽ bị đá nhau dẫn đến lỗi
    public Logger logger;
    public Properties p;

    @BeforeClass(groups = {"Regression", "Master", "Sanity"})
    /*Sau khi tạo group cho test case, chúng ta phải thêm group vào setup và teardown methods trong Base Class.
    Nếu không thêm group vào setup/teardown thì khi chạy group trong testng.xml setup method, teardown method sẽ không được thực thi.
    tạm bỏ qua data driven group, vì: data driven test chạy lâu hơn nên thường chạy riêng.*/

    /*Không phải vì bạn extends Base Class thì các method trong Base Class sẽ tự chạy. Ngay cả khi bạn đã extends Base Class, khi bạn chạy test theo group, thì hai method đó (setup và teardown) cũng sẽ không được chạy.
    Giả sử: LoginTest extends BaseClass
    Điều đó không đảm bảo rằng các method trong BaseClass sẽ chạy. Bởi vì khi bạn chạy test bằng group trong file XML, thì: ➡ TestNG chỉ chạy những method có group tương ứng.
    TestNG không quan tâm class cha, TestNG không quan tâm: method đó nằm ở class cha hay class con, có extends hay không
    Nó chỉ kiểm tra: method đó có tag group hay không
    TestNG chỉ chạy method có group
    Khi chạy group trong XML:
    TestNG chỉ thực thi method có group đó.
    Nó không chạy các method khác, kể cả: @BeforeClass, @AfterClass, setup, teardown dù cho bạn đã extends Base Class.*/
    @Parameters({"os", "browser"})
    public void setup(String os, String br) throws IOException {
        // Loading config.properties file
        FileReader file = new FileReader(".//src//test//resources//config.properties");//cũng là một lớp khác để đọc file, dùng fileInputStrueam như mọi lần đều được ở đây thầy giới thiệu thêm cái này
        p = new Properties();
        p.load(file);

        /*Tại sao chúng ta cần cập nhật Base Class?
        Chúng ta cần cập nhật Base Class vì trong Base Class phải viết một đoạn code để load file log4j2.xml.
        Hiện tại chúng ta chỉ đặt file XML vào project, nhưng chưa có đoạn code nào sử dụng file đó.
        Vấn đề hiện tại
        File log4j2.xml chứa cấu hình logging nhưng:
        Chưa có code nào đọc file XML
        Chưa có code nào load cấu hình log
        Vì vậy chúng ta cần viết code để:
        Load file XML
        Đọc cấu hình logging từ file
        Code này nên đặt ở đâu?
        ➡️ Trong Base Class. Tại sao?
        Vì Base Class là class dùng chung cho tất cả test case. Lý do
        Chúng ta có cần log cho tất cả test case không? Có
        Mỗi test case đều cần:
        log khi bắt đầu test
        log khi thực hiện bước test
        log khi test pass / fal. Cho nên:
        📌 Logging là một hoạt động chung (common activity. Vì vậy
        Phần cấu hình logging phải được đặt trong:
        👉 method setup() của Base Class. Bởi vì:
        setup() chạy trước mỗi test
        Base Class được mọi test case kế thừa*/

        //LogManager lớp được định nghĩa trước
        logger = LogManager.getLogger(this.getClass()); //lấy tên lớp mà ta muốn tạo nhật ký nhng vì đây là lớp chung nên ta dùng cú pháp này để lấy tên class động
        //đối với lớp cụ thể đó nó sẽ lấy logger và lưu trữ vào một biến, vì vậy dùng biên này để tạo nhật ký cho mỗi trường hợp kiểm thử


        //grid standalone os và browser: nếu môi trường thực thi là từ xa
        //Khi muốn chạy automation test trên Selenium Grid, trước tiên chúng ta cần sử dụng Hub URL của Grid, ví dụ: http://localhost:4444/wd/hub. Trong đó localhost:4444 là địa chỉ của Selenium Grid Hub và /wd/hub là endpoint để Selenium WebDriver kết nối với Grid. Tiếp theo, để chỉ định hệ điều hành và trình duyệt mà test sẽ chạy, chúng ta sử dụng class DesiredCapabilities. Thông qua object này, chúng ta có thể thiết lập platform (Windows, Mac, Linux, Unix...) và browser name (Chrome, Edge, Firefox...). Ví dụ: tạo object DesiredCapabilities và dùng các phương thức setPlatform() và setBrowserName() để cấu hình môi trường chạy test. Sau khi cấu hình xong, chúng ta sẽ tạo driver bằng class RemoteWebDriver thay vì ChromeDriver, EdgeDriver hay FirefoxDriver như khi chạy local. Lý do là trong môi trường Grid, test có thể chạy trên nhiều máy và nhiều trình duyệt khác nhau, nên cần sử dụng RemoteWebDriver (là class cha của các driver như ChromeDriver, FirefoxDriver, EdgeDriver). Khi khởi tạo RemoteWebDriver, chúng ta cần truyền vào hai tham số: Hub URL (được chuyển thành URL object bằng new URL()) và object DesiredCapabilities đã cấu hình trước đó. Sau bước này, phần còn lại của test script vẫn giống như khi chạy local, bao gồm mở URL ứng dụng, thực hiện các bước test và kiểm tra kết quả. Để tích hợp Selenium Grid vào framework, chúng ta thêm một parameter execution_env trong file config.properties để xác định môi trường chạy test. Nếu execution_env=local thì test sẽ chạy trên máy local, còn nếu execution_env=remote thì test sẽ chạy trên Selenium Grid. Trong BaseClass, chúng ta sẽ đọc giá trị này từ file properties bằng phương thức getProperty() và dùng điều kiện if để quyết định chạy local execution hay remote execution. Nếu là local thì khởi tạo driver như bình thường (ChromeDriver, EdgeDriver, FirefoxDriver), còn nếu là remote thì sử dụng RemoteWebDriver cùng với Hub URL và DesiredCapabilities để chạy test trên Grid.
        if(p.getProperty("execution_env").equalsIgnoreCase("remote"))
        {
            DesiredCapabilities capabilities = new DesiredCapabilities();

            //os
            if(os.equalsIgnoreCase("windows"))
            {
                capabilities.setPlatform(Platform.WINDOWS);
            }
            else if(os.equalsIgnoreCase("mac"))
            {
                capabilities.setPlatform(Platform.MAC);
            }
            else if(os.equalsIgnoreCase("linux"))
            {
                capabilities.setPlatform(Platform.LINUX);
            }
            else
            {
                System.out.println("No matching os");
                return;
            }

            //browser
            switch(br.toLowerCase())
            {
                case "chrome": capabilities.setBrowserName("chrome"); break;
                case "edge": capabilities.setBrowserName("MicrosoftEdge"); break;
                case "firefox": capabilities.setBrowserName("firefox"); break;
                default: System.out.println("No matching browser"); return;
            }

            driver = new RemoteWebDriver(new URL("http://192.16.59.103:4444"), capabilities);
        }

        if(p.getProperty("execution_env").equalsIgnoreCase("local")) {
            switch (br.toLowerCase()) {
                case "chrome":
                    driver = new ChromeDriver();
                    break;
                case "edge":
                    driver = new EdgeDriver();
                    break;
                case "firefox":
                    driver = new FirefoxDriver();
                    break;
                default:
                    System.out.println("Invalid browser name..");
                    return;
            }
        }

        driver.manage().deleteAllCookies(); //phương thức này sẽ xoá tất cả cookie khỏi trang web nếu bạn đã lưu trữ thông tin cookie
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

        driver.get(p.getProperty("appURL")); //reading url from properties file
        driver.manage().window().maximize();
    }

    @AfterClass(groups = {"Regression", "Master", "Sanity"})
    public void tearDown()
    {
        driver.quit();
    }

    /*Để tạo random data, chúng ta cần tạo một method riêng trong Java.
    Java không có sẵn method built-in cho việc này,
    vì vậy chúng ta phải tạo user-defined method.
    Method này sẽ tạo ra một chuỗi ký tự ngẫu nhiên.
    Ví dụ:
    public String randomString()
    Method này trả về kiểu String.
    Trong Java có một class có sẵn:
    RandomStringUtils
    Trong class này có method:
    randomAlphabetic()
    Method này cho phép bạn tạo chuỗi ký tự ngẫu nhiên.
    Ví dụ:
    RandomStringUtils.randomAlphabetic(5)
    Số 5 nghĩa là chuỗi tạo ra có 5 ký tự.
    Chuỗi này được tạo ngẫu nhiên.
    Ví dụ:
    abcde
    kjhgf
    qwert
    Mỗi lần chạy sẽ khác nhau.
    Class RandomStringUtils không phải của Java core.
    Nó thuộc thư viện:
    commons-lang3
    Vì vậy chúng ta cần thêm dependency:
    commons-lang3
    trong pom.xml.
    Nhờ dependency này chúng ta mới dùng được RandomStringUtils.*/
    public String randomString()
    {
        String generatedString = RandomStringUtils.randomAlphabetic(5);
        return generatedString;
    }
    /*Method này sẽ:
    Tạo chuỗi random 5 ký tự
    Trả về chuỗi đó.*/


    public String randomeNumber()
    {
        String generatednumber = RandomStringUtils.randomNumeric(10);
        return generatednumber;
    }

    public String randomeAlphaNumeric()
    {
        String generatedstring = RandomStringUtils.randomAlphabetic(3);
        String generatednumber = RandomStringUtils.randomNumeric(3);
        return (generatedstring + "@" + generatednumber); //không có phương thức tích hợp sẵn nào tạo random ký tự đặc biệt
    }

    // Thầy lưu ý: Phương thức này dùng chung cho mọi test case nên đặt ở BaseClass
    public String captureScreen(String tname) throws IOException {

        // Thầy giảng: Luôn tạo dấu thời gian để tránh việc ảnh mới ghi đè ảnh cũ khi chạy nhiều lần
        String timeStamp = new SimpleDateFormat("yyyyMMddhhmmss").format(new Date());

        // Thầy giảng: Sử dụng interface TakesScreenshot của Selenium, gán driver vào để chụp
        TakesScreenshot takesScreenshot = (TakesScreenshot) driver;

        // Thầy giảng: Chụp ảnh và lưu vào một file tạm (sourceFile)
        File sourceFile = takesScreenshot.getScreenshotAs(OutputType.FILE);

        // Thầy giảng: Thiết lập đường dẫn đích. Ảnh sẽ nằm trong thư mục \screenshots\ của dự án.
        // Tên file = Tên test method + "_" + dấu thời gian + ".png"
        String targetFilePath = System.getProperty("user.dir") + "\\screenshots\\" + tname + "_" + timeStamp + ".png";
        File targetFile = new File(targetFilePath);

        // Thầy giảng: Sao chép (rename) từ file nguồn sang file đích đã thiết lập
        sourceFile.renameTo(targetFile);

        // Thầy giảng: Cực kỳ quan trọng là phải RETURN đường dẫn này để báo cáo có thể tìm thấy ảnh
        return targetFilePath;
    }
}
