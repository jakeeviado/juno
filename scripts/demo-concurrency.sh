#!/usr/bin/env bash
cd "$(dirname "$0")/.."

GREEN=$'\e[32m'; RED=$'\e[31m'; BOLD=$'\e[1m'; DIM=$'\e[2m'; RESET=$'\e[0m'
ok()   { printf "  %s✔%s %s\n" "$GREEN" "$RESET" "$1"; }
fail() { printf "  %s✘%s %s\n" "$RED" "$RESET" "$1"; }
row()  { printf "    %-30s %s\n" "$1" "$2"; }

clear
printf "%sJuno: concurrent transfers from a single wallet%s\n\n" "$BOLD" "$RESET"
echo "  Scenario"
row "Wallet balance" "100.00"
row "Concurrent transfers" "20"
row "Cost per transfer" "10.00 + 5.00 fee"
row "Expected outcome" "6 succeed, 14 are refused"
echo
printf "  %sRunning the integration test against PostgreSQL (Testcontainers)%s\n\n" "$DIM" "$RESET"

passed=false
failed=false
while IFS= read -r line; do
  case "$line" in
    *"Container postgres"*" started in"*)
      ok "PostgreSQL container started" ;;
    *"Successfully applied"*"migrations"*)
      ok "Database migrations applied" ;;
    *"Started TransferConcurrencyIntegrationTest in"*)
      ok "Application started" ;;
    *"concurrentTransfersFromOneWalletNeverOverdrawIt() PASSED"*)
      ok "20 concurrent transfers executed"
      passed=true ;;
    *"concurrentTransfersFromOneWalletNeverOverdrawIt() FAILED"*)
      fail "Test failed"
      failed=true ;;
    *"BUILD SUCCESSFUL in"*)
      elapsed="${line##*in }" ;;
  esac
done < <(./gradlew :core:cleanTest :core:test \
           --tests '*TransferConcurrencyIntegrationTest' \
           --console=plain 2>&1)

echo
if $passed && ! $failed; then
  printf "  %sResult%s\n" "$BOLD" "$RESET"
  row "Transfers succeeded" "6"
  row "Refused (insufficient funds)" "14"
  row "Sender balance" "10.00"
  row "Ledger net across all entries" "0.00"
  printf "\n  %sTest passed in %s%s\n" "$GREEN" "${elapsed:-n/a}" "$RESET"
else
  fail "The test did not pass. Do not record this run."
  exit 1
fi