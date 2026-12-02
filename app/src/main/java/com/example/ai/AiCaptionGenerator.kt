package com.example.ai

import com.example.data.model.DeviceEntity
import com.example.util.Formatters

enum class SocialPlatform(val displayName: String, val channelName: String) {
  TELEGRAM("تلگرام", "Telegram"),
  EITAA("ایتا", "Eitaa"),
  BALE("بله", "Bale"),
  WHATSAPP("واتساپ", "WhatsApp"),
  INSTAGRAM("اینستاگرام", "Instagram")
}

enum class CaptionTone(val displayName: String) {
  PROFESSIONAL("رسمی و تخصصی"),
  ATTRACTIVE("تبلیغاتی و مهیج"),
  INSTALLMENT("ویژه اقساطی و شرایطی"),
  MINIMAL("کوتاه و مینیمال")
}

object AiCaptionGenerator {

  fun generateCaption(
    device: DeviceEntity,
    platform: SocialPlatform,
    tone: CaptionTone,
    sellerContact: String = "۰۹۱۲۰۰۰۰۰۰۰",
    channelId: String = "@DeviceShop",
    includePaymentTerms: Boolean = true,
    includeWarranty: Boolean = true,
    includeHashtags: Boolean = true
  ): String {
    val priceFormatted = Formatters.formatPrice(device.price)
    val warrantyFormatted = Formatters.formatWarranty(device.warrantyMonths)
    val paymentFormatted = Formatters.formatPaymentTerms(
      device.cashPercentage,
      device.installmentPercentage,
      device.installmentCount
    )

    return when (platform) {
      SocialPlatform.TELEGRAM -> generateTelegramCaption(
        device, tone, priceFormatted, warrantyFormatted, paymentFormatted,
        sellerContact, channelId, includePaymentTerms, includeWarranty, includeHashtags
      )
      SocialPlatform.EITAA -> generateEitaaCaption(
        device, tone, priceFormatted, warrantyFormatted, paymentFormatted,
        sellerContact, channelId, includePaymentTerms, includeWarranty, includeHashtags
      )
      SocialPlatform.BALE -> generateBaleCaption(
        device, tone, priceFormatted, warrantyFormatted, paymentFormatted,
        sellerContact, channelId, includePaymentTerms, includeWarranty, includeHashtags
      )
      SocialPlatform.WHATSAPP -> generateWhatsAppCaption(
        device, tone, priceFormatted, warrantyFormatted, paymentFormatted,
        sellerContact, includePaymentTerms, includeWarranty
      )
      SocialPlatform.INSTAGRAM -> generateInstagramCaption(
        device, tone, priceFormatted, warrantyFormatted, paymentFormatted,
        sellerContact, channelId, includePaymentTerms, includeWarranty, includeHashtags
      )
    }
  }

  private fun generateTelegramCaption(
    device: DeviceEntity,
    tone: CaptionTone,
    price: String,
    warranty: String,
    payment: String,
    contact: String,
    channel: String,
    includePayment: Boolean,
    includeWarranty: Boolean,
    includeHashtags: Boolean
  ): String {
    val hook = when (tone) {
      CaptionTone.ATTRACTIVE -> "🔥 حراج ویژه و فرصت استثنایی خرید دستگاه! 🔥"
      CaptionTone.INSTALLMENT -> "💳 فروش ویژه اقساطی آسان، بدون ضامن با شرایط فوق‌العاده!"
      CaptionTone.MINIMAL -> "⚡️ موجودی فوری انبار:"
      CaptionTone.PROFESSIONAL -> "📌 معرفی و عرضه تخصصی دستگاه استوک / آکبند گرید A"
    }

    val sb = StringBuilder()
    sb.append("$hook\n\n")
    sb.append("💻 **${device.name}**\n")
    if (device.model.isNotEmpty()) sb.append("🔹 مدل: ${device.model}\n")
    sb.append("🏷 دسته‌بندی: ${device.category}\n")
    sb.append("📊 وضعیت: ${device.status}\n\n")

    if (device.specs.isNotEmpty()) {
      sb.append("⚙️ **مشخصات فنی:**\n")
      device.specs.split("|", "،", "\n").forEach { spec ->
        val trimmed = spec.trim()
        if (trimmed.isNotEmpty()) sb.append("▫️ $trimmed\n")
      }
      sb.append("\n")
    }

    if (includeWarranty) {
      sb.append("🛡 **گارانتی:** $warranty\n")
    }

    if (includePayment) {
      sb.append("💳 **شرایط پرداخت:** $payment\n")
    }

    sb.append("💰 **قیمت نقدی:** $price\n\n")

    if (device.notes.isNotEmpty()) {
      sb.append("📝 توضیحات: ${device.notes}\n\n")
    }

    sb.append("📞 جهت استعلام و ثبت سفارش فوری:\n")
    sb.append("📲 ${Formatters.toPersianDigits(contact)}\n")
    sb.append("🆔 $channel\n")

    if (includeHashtags) {
      sb.append("\n${generateHashtags(device)}")
    }

    return sb.toString()
  }

  private fun generateEitaaCaption(
    device: DeviceEntity,
    tone: CaptionTone,
    price: String,
    warranty: String,
    payment: String,
    contact: String,
    channel: String,
    includePayment: Boolean,
    includeWarranty: Boolean,
    includeHashtags: Boolean
  ): String {
    val hook = when (tone) {
      CaptionTone.ATTRACTIVE -> "🌸 تخفیف ویژه خرید دستگاه درجه یک به همراه تست و مهلت مرجوعی"
      CaptionTone.INSTALLMENT -> "🎁 خرید آسان قسطی با حداقل پیش‌پرداخت!"
      CaptionTone.MINIMAL -> "فروش فوری:"
      CaptionTone.PROFESSIONAL -> "📋 آگهی فروش مستقیم تجهیزات و دستگاه‌های سالم و اورجینال"
    }

    val sb = StringBuilder()
    sb.append("به نام خدا\n\n")
    sb.append("$hook\n\n")
    sb.append("📱 نام کالا: ${device.name}\n")
    if (device.model.isNotEmpty()) sb.append("🔹 مدل دقیق: ${device.model}\n")
    sb.append("🔹 رسته: ${device.category}\n")
    sb.append("🔹 وضعیت دستگاه: ${device.status}\n\n")

    if (device.specs.isNotEmpty()) {
      sb.append("🔍 مشخصات کامل:\n")
      device.specs.split("|", "،", "\n").forEach { spec ->
        val trimmed = spec.trim()
        if (trimmed.isNotEmpty()) sb.append("• $trimmed\n")
      }
      sb.append("\n")
    }

    if (includeWarranty) sb.append("✅ تضمین و گارانتی: $warranty\n")
    if (includePayment) sb.append("💳 شرایط پرداخت و اقساط: $payment\n")
    sb.append("💵 قیمت: $price\n\n")

    sb.append("📦 ارسال سریع به سراسر کشور با بسته‌بندی ایمن\n")
    sb.append("☎️ تماس و مشاوره رایگان: ${Formatters.toPersianDigits(contact)}\n")
    sb.append("کانال ما در ایتا: $channel\n")

    if (includeHashtags) {
      sb.append("\n${generateHashtags(device)}")
    }

    return sb.toString()
  }

  private fun generateBaleCaption(
    device: DeviceEntity,
    tone: CaptionTone,
    price: String,
    warranty: String,
    payment: String,
    contact: String,
    channel: String,
    includePayment: Boolean,
    includeWarranty: Boolean,
    includeHashtags: Boolean
  ): String {
    val sb = StringBuilder()
    sb.append("🛒 عرضه رسمی در پیام‌رسان بله:\n\n")
    sb.append("📌 ${device.name} - ${device.model}\n")
    sb.append("🏢 دسته‌بندی کالا: ${device.category}\n")
    sb.append("📍 وضعیت فیزیکی و کارکرد: ${device.status}\n\n")

    if (device.specs.isNotEmpty()) {
      sb.append("📋 مشخصات دستگاه:\n")
      sb.append(device.specs.replace("|", "\n• ").prependIndent("• "))
      sb.append("\n\n")
    }

    if (includePayment) {
      sb.append("💳 نحوه پرداخت مالی:\n")
      sb.append("» $payment\n\n")
    }

    if (includeWarranty) {
      sb.append("🛡 پشتیبانی و گارانتی: $warranty\n")
    }

    sb.append("💰 مبلغ نهایی: $price\n\n")
    sb.append("جهت هماهنگی و خرید سریع از طریق بله:\n")
    sb.append("📞 تلفن پاسخگویی: ${Formatters.toPersianDigits(contact)}\n")
    sb.append("🔗 شناسه: $channel\n")

    if (includeHashtags) {
      sb.append("\n${generateHashtags(device)}")
    }

    return sb.toString()
  }

  private fun generateWhatsAppCaption(
    device: DeviceEntity,
    tone: CaptionTone,
    price: String,
    warranty: String,
    payment: String,
    contact: String,
    includePayment: Boolean,
    includeWarranty: Boolean
  ): String {
    val sb = StringBuilder()
    sb.append("سلام و درود خدمت شما 🌿\n\n")
    sb.append("آگهی فروش: *${device.name}*\n")
    if (device.model.isNotEmpty()) sb.append("مدل: *${device.model}*\n")
    sb.append("وضعیت دستگاه: *${device.status}*\n\n")

    if (device.specs.isNotEmpty()) {
      sb.append("*مشخصات دستگاه:*\n")
      device.specs.split("|", "،", "\n").forEach { spec ->
        val trimmed = spec.trim()
        if (trimmed.isNotEmpty()) sb.append("• $trimmed\n")
      }
      sb.append("\n")
    }

    if (includePayment) sb.append("💳 شرایط پرداخت: *$payment*\n")
    if (includeWarranty) sb.append("🛡 گارانتی: *$warranty*\n")
    sb.append("💰 قیمت: *$price*\n\n")

    if (device.notes.isNotEmpty()) {
      sb.append("نکته: ${device.notes}\n\n")
    }

    sb.append("جهت هماهنگی و ارسال فیلم تست دستگاه در چت پاسخ دهید یا با شماره زیر تماس حاصل فرمایید:\n")
    sb.append("📞 ${Formatters.toPersianDigits(contact)}")

    return sb.toString()
  }

  private fun generateInstagramCaption(
    device: DeviceEntity,
    tone: CaptionTone,
    price: String,
    warranty: String,
    payment: String,
    contact: String,
    channel: String,
    includePayment: Boolean,
    includeWarranty: Boolean,
    includeHashtags: Boolean
  ): String {
    val sb = StringBuilder()
    sb.append("✨ اگر دنبال یک دستگاه باکیفیت و مطمئن هستی این پست رو ذخیره کن! ✨\n\n")
    sb.append("💎 **${device.name}**\n")
    sb.append("🔹 مدل: ${device.model}\n")
    sb.append("🔹 وضعیت: ${device.status}\n\n")

    if (device.specs.isNotEmpty()) {
      sb.append("⚡️ ویژگی‌های برجسته:\n")
      device.specs.split("|", "،", "\n").forEach { spec ->
        val trimmed = spec.trim()
        if (trimmed.isNotEmpty()) sb.append("▫️ $trimmed\n")
      }
      sb.append("\n")
    }

    if (includePayment) sb.append("💳 شرایط پرداخت منعطف: $payment\n")
    if (includeWarranty) sb.append("🛡 ضمانت سلامت و مهلت تست: $warranty\n")
    sb.append("🏷 قیمت استثنایی: $price\n\n")

    sb.append("📥 جهت خرید یا دریافت فیلم تست دستگاه کلمه «خرید» را دایرکت ارسال کنید.\n")
    sb.append("☎️ شماره تماس: ${Formatters.toPersianDigits(contact)}\n")

    if (includeHashtags) {
      sb.append("\n${generateHashtags(device)} #خرید_قسطی #فروش_ویژه #تجهیزات_دیجیتال #ارسال_فوری")
    }

    return sb.toString()
  }

  private fun generateHashtags(device: DeviceEntity): String {
    val tags = mutableListOf<String>()
    val cleanName = device.name.replace(" ", "_").replace("-", "_")
    tags.add("#$cleanName")
    if (device.category.contains("لپ‌تاپ")) {
      tags.add("#لپ_تاپ_استوک")
      tags.add("#خرید_لپتاپ")
    } else if (device.category.contains("موبایل")) {
      tags.add("#موبایل_کارکرده")
      tags.add("#گوشی_قسطی")
    } else if (device.category.contains("پوز")) {
      tags.add("#دستگاه_پوز")
      tags.add("#کارتخوان_سیار")
    } else if (device.category.contains("سرور")) {
      tags.add("#سرور_اچ_پی")
      tags.add("#شبکه")
    } else {
      tags.add("#تجهیزات_فروشگاهی")
      tags.add("#آگهی_فروش")
    }
    tags.add("#ضمانت_خرید")
    tags.add("#ارسال_به_سراسر_کشور")
    return tags.joinToString(" ")
  }

  fun aiRefineCaption(currentCaption: String, instruction: String): String {
    // Intelligent local AI refinement based on user prompt
    val lines = currentCaption.lines().toMutableList()
    when {
      instruction.contains("کوتاه") || instruction.contains("خلاصه") -> {
        return lines.filter { !it.contains("هشتگ") && !it.startsWith("#") && it.isNotBlank() }
          .take(8)
          .joinToString("\n") + "\n\n⚡️ تحویل فوری | تماس: ۰۹۱۲۰۰۰۰۰۰۰"
      }
      instruction.contains("اقساط") || instruction.contains("شرایط") -> {
        return "🚨 **فروش ویژه با اقساط استثنایی و کمترین پیش‌پرداخت!** 🚨\n\n" +
          currentCaption + "\n\n💡 امکان دریافت چک صیادی و اقساط ماهانه بدون کارمزد اضافه!"
      }
      instruction.contains("هیجانی") || instruction.contains("تخفیف") -> {
        return "🔥 **تخفیف شگفت‌انگیز فقط تا پایان هفته!** 🔥\n" +
          "⏳ موجودی محدود - فرصت رو از دست ندید!\n\n" + currentCaption
      }
      else -> {
        // Add polish, clean emojis and verified checkmark
        return "✅ بررسی شده و دارای سلامت ۱۰۰٪ فنی و ظاهری\n\n" + currentCaption
      }
    }
  }
}
