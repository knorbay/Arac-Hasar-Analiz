
# Araç Hasar Analizi ve Değer Kaybı Hesaplama Sistemi

## Proje Hakkında

BMT-209 dersi kapsamında geliştirdiğimiz bu proje, araçların hasar
ve ekspertiz kayıtlarının yönetilmesini, onarım maliyetlerinin
hesaplanmasını ve araçların değer kayıplarının tahmin edilmesini
amaçlamaktadır.

Uygulama hem konsol hem de Swing grafik arayüzü üzerinden
kullanılabilmektedir.

## Proje Ekibi

- Ahmet Kaan Orbay
- Salih Yiğit Ölmez

## Kullanılan Teknolojiler

- Java (JDK 27)
- Apache Maven
- Java Swing
- Gson 2.9.1
- JUnit 5.13.4
- Git ve GitHub

## Projenin Özellikleri

- Araç ekleme ve güncelleme
- Hasar kayıtlarının yönetilmesi
- Parça ve işçilik maliyetlerinin hesaplanması
- Hasar geçmişinin görüntülenmesi
- Ekspertiz kaydı oluşturma ve güncelleme
- Araç değer kaybı hesaplama
- Alım analizi
- İki aracın karşılaştırılması
- TXT formatında rapor oluşturma ve okuma
- JSON formatında veri saklama ve geri yükleme
- 30 saniyelik otomatik kayıt
- Güvenli kapanış

Değer kaybı ve alım analizi sonuçları tahmin niteliğindedir.
Resmî ekspertiz veya sigorta hesaplaması yerine geçmez.

## Kurulum

Projeyi çalıştırmak için JDK 27 ve Apache Maven kurulu olmalıdır.

Kurulumu kontrol etmek için:

```bash
java -version
mvn -version
```

## Derleme

Projenin ana dizininde aşağıdaki komutu çalıştırın:

```bash
mvn clean compile
```

## Test

JUnit testlerini çalıştırmak için:

```bash
mvn clean test
```

Derleme ve test işlemlerini birlikte gerçekleştirmek için:

```bash
mvn clean verify
```

## Uygulamayı Çalıştırma

Öncelikle projeyi derleyin ve gerekli bağımlılıkları hazırlayın:

```bash
mvn clean package dependency:copy-dependencies -DincludeScope=runtime
```

### Konsol Uygulaması

macOS ve Linux:

```bash
java -cp "target/classes:target/dependency/*" tr.bmt209.app.Main
```

Windows:

```bash
java -cp "target/classes;target/dependency/*" tr.bmt209.app.Main
```

### Swing Grafik Arayüzü

macOS ve Linux:

```bash
java -cp "target/classes:target/dependency/*" tr.bmt209.app.Main --gui
```

Windows:

```bash
java -cp "target/classes;target/dependency/*" tr.bmt209.app.Main --gui
```

IntelliJ IDEA üzerinden çalıştırırken Main sınıfına --gui
program argümanı verilerek grafik arayüz açılabilir.
Argüman verilmediğinde konsol uygulaması başlatılır.

## Verilerin Saklanması

Araç, hasar ve ekspertiz kayıtları data/kayitlar.json
dosyasında saklanır.

Uygulama açıldığında önceki kayıtlar yüklenir. Program
çalışırken 30 saniyede bir otomatik kayıt alınır.
Normal kapanış sırasında son kayıt işlemi gerçekleştirilir.

Oluşturulan raporlar reports/ klasöründe TXT formatında
saklanır.

Dosya yolları uygulamanın çalışma dizinine göredir.
Konsol ve Swing uygulamasını aynı kayıt dosyasını kullanacak
şekilde eş zamanlı çalıştırmayın.

## Proje Yapısı

- app: Ana program ve konsol menüleri
- model: Araç, hasar ve ekspertiz sınıfları
- service: Hesaplama, analiz ve raporlama servisleri
- repository: Merkezi kayıt yönetimi
- io: Dosya işlemleri ve thread sınıfları
- exception: Özel hata sınıfları
- util: Yardımcı sınıflar
- ui: Swing grafik arayüzü

## Sunum Videosu

Video bağlantısı sunum kaydı tamamlandıktan sonra eklenecektir.
