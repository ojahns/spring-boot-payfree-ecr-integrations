pluginManagement {
    val payfreeArtifactsRepositoryUser: String? by extra
    val payfreeArtifactsRepositoryPassword: String? by extra

    repositories {
        gradlePluginPortal()
        maven {
            url = uri("https://europe-west3-maven.pkg.dev/payfree/maven")
            credentials {
                username = payfreeArtifactsRepositoryUser
                password = payfreeArtifactsRepositoryPassword
            }
            authentication {
                create<BasicAuthentication>("basic")
            }
        }
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

// add the shared catalog
val payfreeArtifactsRepositoryUser: String? by extra
val payfreeArtifactsRepositoryPassword: String? by extra
dependencyResolutionManagement {
    repositories {
        mavenCentral()
        maven {
            url = uri("https://europe-west3-maven.pkg.dev/payfree/maven")
            credentials {
                username = payfreeArtifactsRepositoryUser
                password = payfreeArtifactsRepositoryPassword
            }
            authentication {
                create<BasicAuthentication>("basic")
            }
        }
    }
    versionCatalogs {
        create("commonLibs") {
            from("io.payfree:shared-catalog:v5.0.3")
        }
    }
}

rootProject.name = "spring-boot-payfree-ecr-integrations"
