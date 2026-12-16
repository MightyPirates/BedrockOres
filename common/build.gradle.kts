val enabledPlatforms = providers.gradleProperty("enabledPlatforms").get()

architectury {
    common(enabledPlatforms.split(","))
}

repositories {
    exclusiveContent {
        forRepository { maven("https://raw.githubusercontent.com/Fuzss/modresources/main/maven/") }
        filter { includeGroup("fuzs.forgeconfigapiport") }
    }
}

dependencies {
    implementation(libs.fabric.loader)
    api(libs.architectury.api)

    // Only for the `net.neoforged.neoforge.common.ModConfigSpec` classes, so the config spec can
    // live in common. NeoForge provides them natively, Fabric gets them from Forge Config API Port.
    compileOnly(libs.fabric.forgeConfigPort)
}
