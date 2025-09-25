#!/bin/bash

echo "🚀 SYOS Testing Suite"
echo "====================="
echo "Running comprehensive tests for Synex Outlet Store system..."
echo ""

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo -e "${BLUE}📋 Test Coverage Summary:${NC}"
echo "✓ Domain Models (Item, Batch, User)"
echo "✓ Authentication System (Login, Registration)"
echo "✓ Item Management (CRUD operations)"
echo "✓ Batch Management (FEFO logic)"
echo "✓ Stock Movement (Shelf ↔ Website)"
echo "✓ Integration Tests (End-to-end scenarios)"
echo "✓ Error Handling & Edge Cases"
echo ""

echo -e "${YELLOW}🧪 Running Maven Tests...${NC}"
mvn test

echo ""
echo -e "${GREEN}📊 Test Results Summary:${NC}"
echo "- Unit Tests: Domain models and individual components"
echo "- Integration Tests: Components working together"
echo "- System Tests: Complete end-to-end functionality"
echo "- Error Handling: Edge cases and validation"
echo ""
echo "✨ Testing complete! Check results above."
