pluginManagement {
    repositories {
        google { content { includeGroupByRegex("androidx.*|com[.]android.*|com[.]google.*") } }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google { content { includeGroupByRegex("androidx.*|com[.]android.*|com[.]google.*") } }
        mavenCentral()
    }
}
rootProject.name = "Fieldlog"
include(":shared", ":androidApp")
