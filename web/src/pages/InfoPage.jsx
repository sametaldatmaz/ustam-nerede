import { ArrowRight } from 'lucide-react'
import Button from '../components/ui/Button'
import { PATHS } from '../utils/paths'
import './pages.css'

// Kurumsal bilgi sayfaları. Yasal metinler taslaktır; yayına almadan önce hukuki onaydan geçmelidir.
const PAGES = {
  about: {
    title: 'Hakkımızda',
    lead: 'Ustam Nerede?, ev ve iş yerleri için ihtiyaç duyulan ustaya hızlı ve şeffaf şekilde ulaşmayı amaçlayan bir hizmet platformudur.',
    sections: [
      {
        heading: 'Nasıl farklıyız?',
        body: 'Platformumuzda teklif toplama yoktur. Kullanıcı hizmet kategorisini seçer, ustaların profillerini ve değerlendirmelerini inceler ve istediği ustadan doğrudan randevu oluşturur.',
      },
      {
        heading: 'Usta profilleri',
        body: 'Ustalar platformda listelenmeden önce yönetici onayından geçer. Değerlendirmeler yalnızca tamamlanan randevulardan sonra yapılabilir.',
      },
    ],
  },
  contact: {
    title: 'İletişim',
    lead: 'Sorularınız ve önerileriniz için iletişim kanallarımız hazırlanıyor.',
    sections: [
      {
        heading: 'Destek',
        body: 'E-posta ve çağrı merkezi bilgilerimiz yayına alındığında bu sayfada paylaşılacaktır.',
      },
    ],
  },
  terms: {
    title: 'Kullanım Koşulları',
    lead: 'Bu metin taslak niteliğindedir ve yayından önce güncellenecektir.',
    sections: [
      {
        heading: 'Hizmetin kapsamı',
        body: 'Ustam Nerede?, kullanıcılar ile ustaları buluşturan bir aracı platformdur. Hizmetin kendisi kullanıcı ile seçtiği usta arasında gerçekleşir.',
      },
      {
        heading: 'Randevular',
        body: 'Randevu talepleri usta tarafından onaylanır veya reddedilir. Kullanıcı, onaylanmış randevusunu randevu saatinden önce iptal edebilir.',
      },
    ],
  },
  privacy: {
    title: 'Gizlilik Politikası',
    lead: 'Bu metin taslak niteliğindedir ve yayından önce KVKK kapsamında güncellenecektir.',
    sections: [
      {
        heading: 'Toplanan bilgiler',
        body: 'Hesap oluşturmak için ad, soyad, e-posta ve isteğe bağlı telefon bilgisi; randevu için adres ve iş açıklaması alınır.',
      },
      {
        heading: 'Bilgilerin paylaşımı',
        body: 'Adres ve telefon bilgileri yalnızca randevunun ilgili ustası ile, randevu süreci için paylaşılır. Şifreler şifrelenmiş (hash) olarak saklanır.',
      },
    ],
  },
}

export default function InfoPage({ page }) {
  const content = PAGES[page]

  return (
    <main className="page">
      <section className="page-hero">
        <div className="container">
          <h1>{content.title}</h1>
          <p>{content.lead}</p>
        </div>
      </section>
      <section className="section">
        <div className="container info-page">
          {content.sections.map((section) => (
            <article key={section.heading} className="panel">
              <h2>{section.heading}</h2>
              <p>{section.body}</p>
            </article>
          ))}
          <Button to={PATHS.providers}>
            Ustaları keşfet <ArrowRight size={18} aria-hidden="true" />
          </Button>
        </div>
      </section>
    </main>
  )
}
