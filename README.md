# 🌍 Entegre Çevre İzleme ve Erken Uyarı Sistemi (Backend API)

![Java](https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=java)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.x-green?style=for-the-badge&logo=spring-boot)
![AWS](https://img.shields.io/badge/AWS-EC2%20%26%20RDS-232F3E?style=for-the-badge&logo=amazon-aws)

**Bartın Üniversitesi & Avrupa Birliği Proje İşbirliği** kapsamında geliştirilen; sahadaki IoT istasyonları, mobil uygulama ve bulut sunucuları arasındaki veri trafiğini yöneten, güvenli ve ölçeklenebilir **Backend RESTful API** servisidir.

## 📖 Proje Hakkında

Bu Backend servisi, projenin "beyni" olarak görev yapar. Sahadaki sensörlerden gelen ham verileri işler, veritabanına kaydeder ve yetkilendirilmiş mobil kullanıcılara sunar. **Amazon Web Services (AWS)** üzerinde 7/24 çalışacak şekilde kurgulanmış olup, **Tuya IoT Platformu** ile "Server-to-Server" haberleşerek görüntü ve sensör verilerini tek bir merkezde toplar.

## 🎯 Temel Amaçlar

* **Veri Merkezileştirme:** Farklı konumlardaki (Bartın ili stratejik noktaları) sensör verilerinin güvenli bir veritabanında toplanması.
* **Güvenlik Yönetimi:** Kullanıcıların kimlik doğrulama (Auth) işlemlerinin yapılması ve veri güvenliğinin sağlanması.
* **Entegrasyon:** Tuya Cloud üzerindeki IP kameralardan alınan görüntülerin HLS protokolü ile mobil uygulamaya aktarılması.
* **Hiyerarşik Yönetim:** Kurumsal yapıya uygun Rol (Admin/Manager/User) mantığının işletilmesi.

## ✨ Teknik Özellikler ve Fonksiyonlar

### 1. 📡 Hibrit Veritabanı Yönetimi (JPA & JDBC)
Veri tutarlılığı ve performans dengesini sağlamak için hibrit bir yapı kullanılmıştır:
* **JPA (Hibernate):** Kullanıcı, Rol ve Organizasyon gibi ilişkisel verilerin yönetimi.
* **JDBC:** Yüksek performans gerektiren sensör verisi listeleme ve toplu işlem (Batch) operasyonları.

### 2. 🔐 Stateless Güvenlik Mimarisi (JWT)
Sistem **Sessionless (Oturumsuz)** çalışır.
* Kullanıcı giriş yaptığında şifreli bir **JWT (JSON Web Token)** üretilir.
* Sunucu RAM'inde oturum tutulmaz, bu sayede sunucu yatayda ölçeklenebilir (Scalable).
* Şifreler veritabanında **BCrypt** algoritması ile hashlenerek saklanır.

### 3. 📹 Güvenli Video Akışı (HLS)
* Tuya Cloud API ile haberleşerek, kameralardan güvenli **HLS (HTTP Live Streaming)** linkleri (`.m3u8`) dinamik olarak çekilir.
* Güvenlik duvarlarına (Firewall) takılmadan standart HTTP portları üzerinden görüntü aktarımı sağlar.

## 🛠️ Sistem Mimarisi ve Teknolojiler

Proje, endüstriyel standartlara uygun **N-Katmanlı (N-Tier)** mimari üzerine kurulmuştur.

| Katman | Teknoloji / Araç | Açıklama |
| :--- | :--- | :--- |
| **Dil** | Java 17 | Backend geliştirme dili. |
| **Framework** | Spring Boot 3 | Web, Security ve Data modülleri. |
| **Sunucu (Cloud)** | AWS EC2 (Linux) | Uygulamanın canlı ortamda barındırılması. |
| **Veritabanı** | AWS RDS (MySQL) | Verilerin yedekli ve güvenli tutulması. |
| **IoT Entegrasyon** | Tuya Cloud API | Sensör ve Kamera verilerinin çekilmesi. |
| **Güvenlik** | Spring Security / JWT | Kimlik doğrulama ve yetkilendirme. |
| **Build Tool** | Maven | Bağımlılık yönetimi ve derleme. |

## 👥 Proje Ekibi

Bu proje, **Bartın Üniversitesi Bilgisayar Mühendisliği** bölümü akademik kadrosu danışmanlığında geliştirilmiştir.

* **Danışman:** Doç. Dr. Evrim Güler
* **Mentor:** Arş. Gör. Furkan Ayaz
* **Geliştiriciler:** Yusuf Kurudere & Osman Yılmaz

## 🚀 Kurulum ve Çalıştırma

Projeyi yerel makinenizde çalıştırmak için:

1.  Repoyu klonlayın:
    ```bash
    git clone [https://github.com/kuruderee/SensorApp-Backend.git](https://github.com/kuruderee/SensorApp-Backend.git)
    ```
2.  `src/main/resources/application.properties` dosyasını kendi veritabanı ve API anahtarlarınızla güncelleyin:
    ```properties
    spring.datasource.url=jdbc:mysql://localhost:3306/sizin_db
    spring.datasource.username=root
    spring.datasource.password=sifreniz
    tuya.client.id=TUYA_ID
    jwt.secret.key=GIZLI_ANAHTAR
    ```
3.  Projeyi derleyin ve çalıştırın:
    ```bash
    mvn clean install
    java -jar target/androidProjee-0.0.1-SNAPSHOT.jar
    ```

## ⚠️ Önemli Not
Bu proje **AWS** servislerine ve **Tuya Cloud** API'larına bağımlıdır. API anahtarları olmadan sensör verileri ve kamera görüntüleri çekilemez. Veritabanı bağlantısı sağlanmadan servis ayağa kalkmaz.

## 📄 Lisans

Bu proje eğitim ve AR-GE amaçlı geliştirilmiş olup, kaynak kodları açık kaynak lisansı altındadır.
