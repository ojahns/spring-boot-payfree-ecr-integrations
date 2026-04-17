plugins {
    alias(libs.plugins.payfree.library)
    alias(libs.plugins.payfree.kotlinJvm)
    alias(libs.plugins.payfree.springWebFlux)
}

java {
    withSourcesJar()
}

tasks.jar {
    from(configurations["extraLib"])
}

configurations {
    create("extraLib")
}

dependencies {
    implementation(commonLibs.spring.boot.starterSecurityOauth2Client)
//    implementation(libs.jackson.annotations)
//    implementation(libs.jackson.databind)
}

publishing {
    publications {
        create<MavenPublication>("payfree-server-webclient") {
            from(components["java"])
            pom {
                name = "payfree server webclient"
                description = "payfree server webclient with oauth password credentials"
                url = "https://github.com/payfree-io/payfree-server-webclient"
                organization {
                    name = "payfree GmbH"
                    url = "https://payfree.io"
                }
                developers {
                    developer {
                        id = "blatobi"
                        name = "Tobias Blaschke"
                        email = "tobias.blaschke@payfree.io"
                    }
                }
                scm {
                    connection = "scm:git:git://github.com/payfree-io/payfree-server-webclient.git"
                    developerConnection = "scm:git:ssh://git@github.com:payfree-io/payfree-server-webclient.git"
                    url = "https://github.com/payfree-io/payfree-server-webclient"
                }
            }
        }
    }
}