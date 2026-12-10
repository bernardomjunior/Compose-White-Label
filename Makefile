# Common project commands. Run `make <target>` from the project root.
#
#   make run desktop (dnd|handbook)   Run the Desktop app (Windows / Linux)
#   make run android (dnd|handbook)   Install and launch the Android app on a connected device or emulator
#   make test                         Run all unit tests (JVM and Android host)
#   make lint                         Run ktlint and detekt (plain and with type resolution) on every module
#   make format                       Fix ktlint formatting issues in place

# Gradle wrapper that matches the OS.
ifeq ($(OS),Windows_NT)
GRADLE := gradlew.bat
else
GRADLE := ./gradlew
endif

# Android launch settings. Override on the command line if they change, for example:
#   make run android handbook APP_ID=com.example.app
ADB ?= adb
APP_ID ?= com.bernardo.whitelabel
MAIN_ACTIVITY ?= .MainActivity

# `make run desktop handbook` is parsed by make as three goals: `run`, `desktop` and `handbook`.
# The platform and sample words are read from the goals and do nothing on their own.
PLATFORM := $(firstword $(filter desktop android,$(MAKECMDGOALS)))
SAMPLE := $(firstword $(filter dnd handbook,$(MAKECMDGOALS)))

.PHONY: run desktop android dnd handbook test lint format

run:
ifeq ($(SAMPLE),)
	@echo "Usage: make run (android|desktop) (dnd|handbook)"
	@exit 1
else ifeq ($(PLATFORM),desktop)
	$(GRADLE) :desktopApp:run -Pwhitelabel.sample=$(SAMPLE)
else ifeq ($(PLATFORM),android)
	$(GRADLE) :app:installDebug -Pwhitelabel.sample=$(SAMPLE)
	$(ADB) shell am start -n $(APP_ID)/$(MAIN_ACTIVITY)
else
	@echo "Usage: make run (android|desktop) (dnd|handbook)"
	@exit 1
endif

desktop android:
	@$(if $(filter run,$(MAKECMDGOALS)),:,echo "Usage: make run $@ (dnd|handbook)"; exit 1)

dnd handbook:
	@$(if $(filter run,$(MAKECMDGOALS)),:,echo "Usage: make run (android|desktop) $@"; exit 1)

test:
	$(GRADLE) jvmTest testAndroidHostTest :network-gradle-plugin:test

# `detekt` has no type resolution. The detekt<Main|Test><Target> tasks do, which rules such as
# NamedArguments need. Gradle runs each name in every module that has it.
lint:
	$(GRADLE) ktlintCheck detekt detektMainJvm detektTestJvm detektMainAndroid detektHostTestAndroid --continue

format:
	$(GRADLE) ktlintFormat
