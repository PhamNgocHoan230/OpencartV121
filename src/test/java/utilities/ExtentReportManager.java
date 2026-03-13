package utilities;
import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import TestBase.BaseClass;
public class ExtentReportManager implements ITestListener{
    public ExtentSparkReporter sparkReporter;
    public ExtentReports extent;
    public ExtentTest test;

    String repName; //tên báo cáo

    //Khi tôi chạy đoạn này, khi phương thức onStart được thực thi thì nó sẽ lấy (capture) Test Context.
    //Test Context ở đây nghĩa là thông tin về test method nào đang được chạy.
    //Vì vậy, tất cả các chi tiết của test method đang được thực thi sẽ được lưu vào biến này.
    //Nhờ biến này, chúng ta có thể lấy được thông tin của test method trong quá trình chạy test.
    public void onStart(ITestContext testContext) {

        /*SimpleDateFormat df=new SimpleDateFormat("yyyy.MM.dd.HH.mm.ss"); //lớp này có sẵn trong java (xem phần import)
        Date dt=new Date(); //để tạo ngày trong java dùng lớp Date, Tạo thời gian hiện tại của hệ thống.
        String currentdatetimestamp=df.format(dt); //SimpleDateFormat là class trong Java dùng để định dạng lại thời gian. format() dùng để chuyển object Date thành String theo format mình muốn.
        */
        /*thay v viết 3 dòng ta có thể tạo timestamp bằng 1 dòng này*/
        String timeStamp = new SimpleDateFormat("yyyy.MM.dd.HH.mm.ss").format(new Date());// time stamp
        repName = "Test-Report-" + timeStamp + ".html";
        sparkReporter = new ExtentSparkReporter(".\\reports\\" + repName);// specify location of the report

        sparkReporter.config().setDocumentTitle("opencart Automation Report"); // Title of report
        sparkReporter.config().setReportName("opencart Functional Testing"); // name of the report
        sparkReporter.config().setTheme(Theme.DARK);

        extent = new ExtentReports();
        extent.attachReporter(sparkReporter);
        extent.setSystemInfo("Application", "opencart");
        extent.setSystemInfo("Module", "Admin");
        extent.setSystemInfo("Sub Module", "Customers");
        /*Dòng này dùng để thêm thông tin hệ thống vào Extent Report.
        Cụ thể:
        "User Name" → tên hiển thị trên report
        System.getProperty("user.name") → lấy username của máy tính đang chạy test
        Ví dụ:
        Máy bạn login Windows bằng tài khoản:
        hoan
        Thì report sẽ hiển thị:
        User Name : hoan
        Không lấy từ file config
        Lấy từ System Environment của máy
        Thông qua hàm:
        System.getProperty()
        Đây là method có sẵn của Java để lấy thông tin từ hệ điều hành.*/
        extent.setSystemInfo("User Name", System.getProperty("user.name"));
        extent.setSystemInfo("Environemnt", "QA");

        /*Test Context thực ra chỉ là thông tin về test method nào đang được thực thi.
        Những chi tiết của test method đang chạy sẽ được lưu vào biến này.
        Nhờ biến này, tôi có thể lấy được XML test hiện tại.
        Tức là test này đang được chạy từ file XML nào, thì tôi sẽ lấy được file XML đó.
        Từ file XML này, chúng ta sẽ lấy các parameter.
        Bạn còn nhớ khi chạy file XML không?
        Chúng ta đã truyền các parameter như os và browser từ file XML.
        Những giá trị này chúng ta cần lấy ra và đưa vào report.
        Ví dụ:
        hệ điều hành nào đang được truyền vào
        tên browser nào đang được truyền vào
        Hai giá trị này chúng ta cần capture (lấy) và hiển thị trong report.*/
        String os = testContext.getCurrentXmlTest().getParameter("os");
        extent.setSystemInfo("Operating System", os);
        /*Vậy làm sao để lấy các giá trị này từ file XML một cách dynamic?
        Quy trình như sau:
        Từ test context → lấy XML test hiện tại
        Từ XML test → lấy parameter os
        Tương tự:
        từ test context → lấy XML test hiện tại
        từ XML test → lấy parameter browser
        Hai câu lệnh này sẽ lấy giá trị hệ điều hành và browser từ file XML,
        tức là từ file XML mà bạn đã dùng để chạy test.
        Như vậy:
        hệ điều hành
        tên browser
        đều được lấy động từ file XML.
        Bạn truyền browser nào, hệ điều hành nào trong XML thì report cũng sẽ hiển thị đúng giá trị đó.*/
        String browser = testContext.getCurrentXmlTest().getParameter("browser");
        extent.setSystemInfo("Browser", browser);

        /*Ngoài ra chúng ta còn có thể lấy thông tin về group của test methods.
        Ví dụ:
        Tôi chạy một số test case thuộc một group nào đó,
        thì thông tin group đó cũng có thể được hiển thị trong report.
        Để làm điều đó:
        từ test context → lấy XML file hiện tại
        Phương thức:
        getCurrentXmlTest()
        sẽ trả về file XML mà chúng ta đang chạy.
        Từ XML đó chúng ta gọi:
        getIncludedGroups()
        Phương thức này sẽ lấy các group được khai báo trong phần <include> của file XML.
        Ví dụ bạn chạy grouping XML file
        thì trong đó sẽ có các include groups.
        Lệnh này sẽ lấy tên các group đã khai báo trong phần include
        và hiển thị chúng trong report.
        Nhưng có một vấn đề:
        Giả sử tôi chạy master suite và không có group nào cả.
        Nếu không có group thì làm sao lấy được?
        Vì vậy chúng ta phải kiểm tra điều kiện trước.
        testContext.getCurrentXmlTest().getIncludedGroups()
        sẽ trả về danh sách các group dưới dạng List Collection.
        Nếu danh sách này rỗng (empty)
        → nghĩa là không có group nào được chạy.
        Trong trường hợp đó:
        không hiển thị thông tin group trong report
        Nếu có group thì:
        dùng not operator (!) để kiểm tra
        Nếu danh sách không rỗng thì:
        includeGroups.toString()
        sẽ thêm tất cả tên group vào report.
        Nhưng trước khi thêm, chúng ta phải kiểm tra xem có group hay không.
        nếu có → thêm vào report
        nếu không có → không thêm
        (Khi chạy cross-browser testing: Chrome → tạo một report Firefox → tạo một report khác Như vậy sẽ tạo nhiều report cho nhiều browser khác nhau. Nhưng phần cross-browser testing tôi sẽ giải thích sau, nên tạm thời bỏ qua phần đó.)Thầy chỉ đang giải thích khả năng mở rộng của framework thôi, chứ bài hiện tại chỉ tạo 1 report duy nhất.*/
        List<String> includedGroups = testContext.getCurrentXmlTest().getIncludedGroups();
        if(!includedGroups.isEmpty()) {
            extent.setSystemInfo("Groups", includedGroups.toString());
        }
    }

    /*Ở đây chúng ta tạo một test case mới trong report.
    Vậy chính xác nó làm gì?
    Nó sẽ tạo một entry (một dòng mới) cho test case trong report.
    Thông tin này được lấy từ đối tượng result.
    Bởi vì mỗi khi phương thức onTestSuccess() được kích hoạt,
    thì result sẽ chứa toàn bộ thông tin kết quả của test method vừa chạy.
    Từ đối tượng result, chúng ta có thể lấy được:
    class nào đã được thực thi
    method nào đã được thực thi
    nhóm (group) nào của test method
    Từ result trước hết chúng ta lấy class đã được chạy.
    Sau đó từ class đó lấy tên của class.
    Bạn thấy chúng ta đang chạy các test case nằm trong các class, đúng không?
    class chính là test case
    method là các bước test bên trong class
    Thông thường trong ExtentReports,
    report sẽ hiển thị tên method.
    Nhưng ở đây tôi không muốn hiển thị tên method,
    tôi muốn hiển thị tên class.
    Bởi vì class mới thực sự đại diện cho test case.
    Do đó tôi làm như sau:
    từ result → lấy class
    từ class → lấy tên class
    Sau đó dùng tên class đó để tạo một entry mới trong report.
    Ngoài ra, từ đối tượng result của test method vừa chạy,
    tôi cũng lấy được group mà test method đó thuộc về.
    Những group này cũng sẽ được thêm vào test trong report.
    Như vậy trong report:
    chúng ta có tên test case
    đồng thời cũng có thông tin group mà test case thuộc về
    Cuối cùng tôi thêm log trạng thái PASS.
    Tôi dùng:
    result.getName()
    để lấy tên test,
    và thêm message:
    got successfully executed
    để thông báo rằng test đã chạy thành công.*/
    public void onTestSuccess(ITestResult result) {

        test = extent.createTest(result.getTestClass().getName());
        test.assignCategory(result.getMethod().getGroups()); // to display groups in report
        test.log(Status.PASS, result.getName()+" got successfully executed");

    }

    /*Về phương thức onTestFailure, từ kết quả (result), chúng ta sẽ lấy ra tên class. Đầu tiên lấy class, sau đó lấy tên, và với tên đó chúng ta tạo một bài test. Chúng ta cũng gán danh mục (category)—bài test đó thuộc về nhóm nào. Danh mục ở đây không có gì mới, nó chính là 'nhóm' (group) thôi. Vậy nên assignCategory(result.getMethod().getGroups()). Từ kết quả, từ phương thức, chúng ta lấy tất cả các nhóm mà phương thức đó đã được thêm vào và đưa chúng vào bài test cụ thể. Đó gọi là assignCategory.
    Nhưng trong onTestFailure, chúng ta cần làm thêm một vài thứ bổ sung. Bên cạnh việc in ra trạng thái thất bại và thông báo lỗi, chúng ta nên đính kèm ảnh chụp màn hình (screenshot) của lỗi đó vào báo cáo. Vậy làm thế nào? Chúng ta cần thay đổi một chút.
    Phương thức onTestFailure này sẽ được kích hoạt khi nào? Bất cứ khi nào một phương thức test bị thất bại. Sau khi thực thi các câu lệnh này, trong BaseClass mà chúng ta đã tạo, chúng ta nên thêm một phương thức nữa để chụp màn hình. Vì phương thức chụp màn hình là dùng chung cho tất cả các test case, nên ta sẽ đặt nó trong BaseClass.
    Đây là phương thức tôi đã thêm (captureScreen). Nó sẽ nhận một cái tên (tname) làm tham số vì chúng ta cần đặt tên cho ảnh chụp. Thông thường, chúng ta sẽ lấy luôn tên của phương thức test làm tên ảnh. Bên trong phương thức này, ảnh chụp phải được lưu kèm với dấu thời gian (timestamp). Tại sao? Vì đôi khi cùng một trang, cùng một test case nếu bạn chạy nhiều lần, ảnh mới sẽ ghi đè lên ảnh cũ nếu trùng tên. Do đó, hãy luôn lưu file với timestamp.
    Tôi sử dụng SimpleDateFormat (import từ java.text) và Date (import từ java.util). TakesScreenshot và OutputType thì import từ Selenium. Chúng ta gán driver cho đối tượng chụp ảnh. Chúng ta có file nguồn (sourceFile), nhưng phải sao chép nó vào file đích (targetFile). File đích nằm ở đâu? Trong thư mục dự án, tại thư mục screenshots, với tên là tname nối với dấu gạch dưới và timestamp, định dạng .png. Sau đó, dùng lệnh renameTo để chuyển file nguồn vào file đích. Cuối cùng, phương thức này trả về đường dẫn (targetFilePath)—nơi chính xác mà ảnh chụp đang tọa lạc.
    Tại sao phải trả về đường dẫn? Vì chúng ta cần dùng đường dẫn này trong ExtentReportManager để đính kèm ảnh vào báo cáo. Nếu không trả về đường dẫn, ảnh sẽ chỉ nằm trong thư mục mà không xuất hiện trong báo cáo.
    Vậy ai sẽ gọi phương thức này? Chúng ta sẽ gọi nó ngay trong onTestFailure. Tại sao? Vì onTestFailure chỉ chạy khi có lỗi. Trong ExtentReportManager, tôi tạo một đối tượng của BaseClass (new BaseClass()) và gọi captureScreen. Tôi lấy tên phương thức lỗi từ result.getName() để truyền vào. Phương thức này trả về đường dẫn ảnh, tôi lưu vào biến imgPath. Cuối cùng, dùng test.addScreenCaptureFromPath(imgPath) để đính kèm vào báo cáo. Tôi đặt nó trong khối try-catch để phòng trường hợp không tìm thấy file hoặc ảnh chụp không thành công, nó sẽ không làm treo chương trình mà chỉ in ra cảnh báo lỗi."*/
    public void onTestFailure(ITestResult result) {
        // Thầy giảng: Từ kết quả (result), lấy tên class để tạo mục kiểm thử trong báo cáo
        test = extent.createTest(result.getTestClass().getName());

        // Thầy giảng: Lấy thông tin nhóm (groups) từ phương thức test và gán vào danh mục (category)
        test.assignCategory(result.getMethod().getGroups());

        // Thầy giảng: Ghi nhật ký trạng thái FAIL và in ra tên test bị lỗi
        test.log(Status.FAIL, result.getName() + " got failed");

        // Thầy giảng: In thêm thông báo lỗi chi tiết (Throwable) vào báo cáo
        test.log(Status.INFO, result.getThrowable().getMessage());

        try {
            // Thầy giảng: Vì captureScreen không phải static, ta tạo đối tượng BaseClass để gọi nó.
            // Truyền vào tên của test case bị lỗi lấy từ result.getName()
            //Vì lớp ExtentReportManager không kế thừa (extends) từ BaseClass, và phương thức captureScreen không phải là static, nên về mặt kỹ thuật trong Java, bạn bắt buộc phải tạo ra một "thể hiện" (instance) của lớp đó thì mới chạm vào phương thức đó được.
            //Thầy viết gộp lại để tiết kiệm dòng code. Đối tượng này được tạo ra, thực hiện xong việc chụp ảnh rồi sẽ bị trình dọn rác (Garbage Collector) của Java "hốt" đi vì không còn biến nào tham chiếu đến nó nữa.

            //String imgPath = new BaseClass().captureScreen(result.getName());

            //cách cải tiến chuyên nghiệp hơn:
            /* BƯỚC QUAN TRỌNG:
           result.getInstance() trả về đối tượng (Object) của class Test đang chạy.
           Vì class Test đó (ví dụ TC_001) đã extends BaseClass,
           nên ta ép kiểu (cast) nó về BaseClass để dùng được hàm captureScreen.
           */
            BaseClass currentTestInstance = (BaseClass) result.getInstance();

            // Bây giờ, currentTestInstance.driver CHÍNH LÀ cái driver đang mở trình duyệt và bị lỗi.
            String imgPath = currentTestInstance.captureScreen(result.getName());
            /*Cách làm,                 Cơ chế,                      Ưu điểm,                                       Nhược điểm
            new BaseClass(),        Tạo đối tượng mới tinh.,        Code nhìn gọn.,                                  Driver bị NULL. Không chụp được ảnh.
            static driver,          Dùng chung 1 driver duy nhất.,  "Dễ làm, chạy được ngay.",                       Không chạy song song được. Dễ loạn driver.
            result.getInstance(),   Mượn đúng Driver đang chạy.,    "Chạy song song tốt, an toàn, chuẩn OOP.",      "Phải ép kiểu (casting), hơi lạ với người mới."*/

            // Thầy giảng: Sau khi có đường dẫn ảnh trả về, ta đính kèm nó vào báo cáo Extent Report
            test.addScreenCaptureFromPath(imgPath);

        } catch (IOException e1) {
            // Thầy giảng: Đặt trong try-catch để nếu không tìm thấy ảnh thì chương trình không bị dừng.
            // printStackTrace sẽ in cảnh báo lỗi ra màn hình console.
            e1.printStackTrace();
        }

            }

    public void onTestSkipped(ITestResult result) {
        test = extent.createTest(result.getTestClass().getName());
        test.assignCategory(result.getMethod().getGroups());
        test.log(Status.SKIP, result.getName()+" got skipped");
        test.log(Status.INFO, result.getThrowable().getMessage());
    }

    public void onFinish(ITestContext testContext) {

        /*Trong phương thức onFinish chúng ta phải làm một vài việc. Thực ra chỉ cần một dòng lệnh này là đủ:
        extent.flush();
        Phương thức này sẽ tổng hợp tất cả thông tin từ report và cuối cùng tạo ra report.
        Chỉ một câu lệnh này là đủ trong onFinish, nhưng tôi đã viết thêm một câu lệnh bổ sung. Nó làm gì?
        Thông thường report sẽ được tạo trong thư mục reports. Nếu bạn muốn mở report, bạn phải:
        vào thư mục reports
        right click vào file report
        chọn open in browser
        Tức là chúng ta phải mở thủ công (manual).
        Để tránh việc này, giả sử ngay sau khi tôi chạy test case, ngay khi report được tạo, nó sẽ tự động mở ngay lập tức. Tôi không muốn mở report thủ công, tôi muốn report tự động mở.
        Để làm điều đó chúng ta có thể thêm đoạn code này.
        Đoạn code này sẽ làm gì?
        Từ project location, vào thư mục reports, và report name mà chúng ta đã truyền ở đây. Chúng ta đã tạo report name này rồi, đúng không? Với cùng tên report đó, tôi đang tham chiếu lại nó và lưu vào một biến.
        Thực ra đây chính là path của report.
        Sau đó chúng ta phải tạo một file object:
        File extentReport = new File(...);
        Bởi vì extentReport.html cũng là một file, nên chúng ta tạo một File object và truyền location này vào.
        Bây giờ extentReport này đại diện cho file report.
        Sau đó chúng ta gọi một method của class Desktop. Đây là class có sẵn (predefined class).
        Trong class này có method:
        getDesktop().browse()
        Và extentReport mà chúng ta đã lấy được sẽ được truyền vào.
        Method browse() này sẽ tự động mở report trên browser.
        Chúng ta không cần phải right click, không cần mở report thủ công, nó sẽ tự động mở report trên browser.
        Tại sao tôi đặt nó trong try-catch block?
        Ví dụ nếu file report không tồn tại, thì exception sẽ xảy ra. Vì vậy tôi đặt nó trong try-catch block.
        Đây chỉ là đoạn code bổ sung (optional code).
        Nếu bạn muốn thì có thể viết, nếu không thì comment lại cũng không sao.
        Bạn có thể comment đoạn code này, vì nếu bạn thêm đoạn code này thì không cần mở report thủ công nữa, report sẽ tự động mở.*/
        extent.flush();
        String pathOfExtentReport = System.getProperty("user.dir")+"\\reports\\"+repName;
        File extentReport = new File(pathOfExtentReport);

        try {
            Desktop.getDesktop().browse(extentReport.toURI());
        } catch (IOException e) {
            e.printStackTrace();
        }

        /*
        try {
            // Tạo URL trỏ tới file report trong thư mục reports của project
            URL url = new URL("file:///" + System.getProperty("user.dir") + "\\reports\\" + repName);

            // Tạo đối tượng email dạng HTML
            ImageHtmlEmail email = new ImageHtmlEmail();

            // Thiết lập nguồn dữ liệu cho email (lấy nội dung từ file report)
            email.setDataSourceResolver(new DataSourceUrlResolver(url));

            // Thiết lập server SMTP của Gmail
            email.setHostName("smtp.googlemail.com");

            // Thiết lập cổng SMTP của Gmail
            email.setSmtpPort(465);

            // Thiết lập tài khoản và mật khẩu để gửi email
            email.setAuthenticator(new DefaultAuthenticator("pavanoltraining@gmail.com", "password"));

            // Bật kết nối SSL để gửi email an toàn
            email.setSSLOnConnect(true);

            // Thiết lập địa chỉ người gửi
            email.setFrom("pavanoltraining@gmail.com"); // Sender

            // Thiết lập tiêu đề email
            email.setSubject("Test Results");

            // Nội dung email
            email.setMsg("Please find Attached Report....");

            // Địa chỉ người nhận email
            email.addTo("pavankumar.busya@gmail.com"); // Receiver

            // Đính kèm file report vào email
            email.attach(url, "extent report", "please check report...");

            // Gửi email
            email.send();

        }
        catch(Exception e) {
            e.printStackTrace();
        }
        //Đoạn code này thực sự sẽ **tự động gửi report bất cứ khi nào report được tạo ra**. Vì vậy để làm được điều đó, trước tiên chúng ta cần lấy report. Chúng ta đã có report trong **thư mục reports**, đúng không? Và report này ở **định dạng HTML**. Chúng ta thường mở report này trên trình duyệt, vì vậy ở đây chúng ta cần **chuyển đường dẫn của report sang định dạng URL**. Khi bạn mở report trong trình duyệt thì bạn sẽ thấy **URL xuất hiện trên thanh địa chỉ**, đúng không? Thực ra đó chính là **định dạng URL**: `file:` + thư mục project hiện tại + thư mục `reports` + tên report. Đây là đường dẫn mà chúng ta sẽ **chuyển đổi sang URL**. Sau đó chúng ta có một số class như **ImageHtmlEmail** và những thứ tương tự, nhưng trước hết chúng ta cần **thêm dependency**, bởi vì hiện tại chúng ta **chưa thêm dependency Java email**. Vì vậy hãy vào **Maven Repository** và tìm **Java email**, cụ thể là **Apache Commons Email**, bạn có thể dùng **version 1.6.0**. Sau đó mở **pom.xml** và **thêm dependency này**. Khi quay lại code, chúng ta sẽ có class **ImageHtmlEmail**, và chúng ta cần **import các package liên quan** như `DataSourceUrlResolver` và những thứ khác. Sau khi import xong, việc đầu tiên là **chuyển đường dẫn report sang URL**, sau đó tiếp theo là **tạo email**. Có khá nhiều phần trong đoạn code này, nhưng tôi sẽ chỉ nói những phần **quan trọng nhất mà bạn cần thay đổi**. Ví dụ **email host name và port number** phụ thuộc vào **email server mà bạn sử dụng**. Đoạn code này **chỉ hoạt động với Gmail**. Nếu bạn muốn dùng **Yahoo mail** hoặc nếu bạn làm việc trong một công ty và có **corporate email** kiểu như `yourname@yourcompany.com` thì các giá trị này sẽ **thay đổi**, nó **không phải là giá trị cố định**. Đoạn code này dành riêng cho **Google Gmail**, kèm theo **port number** tương ứng. Sau đó bạn cần cung cấp **thông tin xác thực (authentication)**, tức là **email của người gửi và mật khẩu**. Tiếp theo là **địa chỉ người gửi**, **tiêu đề email**, và **nội dung email** mà bạn muốn viết trong phần body. Sau đó là **người nhận email**, bạn có thể thêm **một email** hoặc **nhiều email**. Trong thực tế nếu muốn gửi cho nhiều người, các công ty thường tạo một thứ gọi là **distribution list (DL)**. Ví dụ trong một team có **10 hoặc 20 người**, nếu manager muốn gửi email cho tất cả mọi người thì họ sẽ **không thêm từng người vào CC**, mà sẽ tạo **một email chung đại diện cho cả team**, email đó chứa tất cả thành viên, gọi là **distribution list**. Vì vậy thông thường bạn sẽ **đặt email DL ở đây**. Sau đó chúng ta cần **đính kèm file vào email**, gồm **URL của file report, tên file attachment và một thông điệp ngắn**. Cuối cùng gọi method **send()**, method này sẽ **tự động gửi email**. Nếu có vấn đề xảy ra khi gửi email, ví dụ **file không được đính kèm đúng cách** hoặc **email gửi thất bại**, thì **khối catch sẽ được thực thi**. Vì vậy đoạn code này có thể được dùng để **tự động gửi email report cho cả team**. Bạn có thể **tự thử sau**, nhưng bạn cần **cung cấp email của chính mình và mật khẩu email**.
        */
    }
}
