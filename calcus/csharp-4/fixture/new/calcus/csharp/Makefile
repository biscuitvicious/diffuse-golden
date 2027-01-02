DOTNET ?= dotnet
PYTHON ?= python3
SCRIPT := ./calcus
ENV := DOTNET_CLI_TELEMETRY_OPTOUT=1 DOTNET_NOLOGO=1

.PHONY: all build unit acceptance test clean

all: build

build:
	@if [ -f obj/project.assets.json ]; then $(ENV) $(DOTNET) build Calcus.csproj --nologo --no-restore -v quiet; else $(ENV) $(DOTNET) build Calcus.csproj --nologo -v quiet; fi
	@if [ -f tests/obj/project.assets.json ]; then $(ENV) $(DOTNET) build tests/Calcus.Tests.csproj --nologo --no-restore -v quiet; else $(ENV) $(DOTNET) build tests/Calcus.Tests.csproj --nologo -v quiet; fi

unit: build
	$(ENV) $(DOTNET) tests/bin/Debug/net10.0/Calcus.Tests.dll

acceptance: build
	$(PYTHON) ../harness/run_acceptance.py --stage 4 -- $(SCRIPT)

test: unit acceptance

clean:
	rm -rf bin obj tests/bin tests/obj
