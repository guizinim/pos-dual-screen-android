# POS PDV - Point of Sale System with Dual Screen Support

A POS application with dual independent screen functionality for attendant-customer interactions. Implements Android Presentation API for synchronized multi-display operation with automatic secondary-screen handling.

## Overview

This application implements a POS system where:
- **Attendant Screen** (primary): Order management interface (always visible)
- **Customer Screen** (secondary): Starts with a "Show menu" button; after tapping, displays the menu for selections

The system maintains state synchronization between both screens with attendant control over order modifications.

## Architecture

### Core Components

- **MainActivity (Attendant Interface)**: 
  - Single source of truth for order state
  - Order management (add, remove, modify quantities)
  - State synchronization with customer display

- **ViceScreenPresentation (Customer Interface)**:
  - Menu display on secondary screen
  - Forwards customer selections to main activity
  - Updates counters based on attendant state

### Data Flow

```
Customer Screen → Selection → MainActivity → State Update → Customer Screen Update
```

## Key Features

- **Dual Screen Management**: Automatic discovery and utilization of secondary displays (opens/closes Presentation on connect/disconnect)
- **Real-time Synchronization**: Bidirectional communication between screens
- **Order Management**: CRUD operations for order items
- **State Consistency**: Centralized state management
- **UI**: Interface design for both screens

## Technical Implementation

### Secondary Display Discovery

```kotlin
private fun multiInit(context: Context) {
    try {
        val dm = context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
        val displays: Array<Display> = dm.displays
        for (display in displays) {
            val metrics = DisplayMetrics()
            display.getMetrics(metrics)
            if (display.displayId != 0) {
                mPresentation?.dismiss()
                mPresentation = ViceScreenPresentation(this, context, display)
                mPresentation?.show()
                binding.txtStatus.text = "Status: showing on screen ${display.displayId}"
                return
            }
        }
        mPresentation?.dismiss()
        mPresentation = null
        binding.txtStatus.text = "Status: no secondary display detected"
    } catch (e: Exception) {
        binding.txtStatus.text = "Error: ${e.message}"
        e.printStackTrace()
    }
}

```

### Customer Interaction Handling

```kotlin
fun onCustomerItemClicked(itemName: String) {
    val current = attendantItems[itemName] ?: 0
    attendantItems[itemName] = current + 1
    renderOrders()
}
```

### State Synchronization

```kotlin
private fun pushCountsToPresentation() {
    mPresentation?.updateFromAttendant(attendantItems)
}
```

## Technical Requirements

### Dependencies
- **Android SDK**: API level 21+ (Android 5.0)
- **Kotlin**: 1.8+
- **Android Jetpack**: DataBinding, ConstraintLayout
- **Hardware**: Device with secondary display support

### Build Configuration
```gradle
compileSdk 34
minSdk 21
targetSdk 34
```

## Project Structure

```
app/
├── src/main/
│   ├── java/com/example/pospdv/
│   │   ├── MainActivity.kt           # Attendant interface & state management
│   │   └── ViceScreenPresentation.kt # Customer screen implementation
│   └── res/
│       └── layout/
│           ├── activity_main.xml     # Attendant UI layout
│           └── presentation_main.xml # Customer screen layout
```

## Setup and Installation

### Prerequisites
1. Android development environment
2. Device with secondary display capability
3. External display

### Running the Application
1. **Clone and Build**:
   ```bash
   git clone <repository-url>
   cd POSpdv
   ./gradlew build
   ```

2. **Connect Secondary Display**:
   - Physical: Connect via HDMI/USB-C
   - Virtual: Enable virtual displays in developer options

3. **Launch Application**:
   - Install APK on target device
   - Dual-screen mode starts automatically when a secondary display is connected
   - On the customer (secondary) screen, tap "Show menu" to reveal the menu

## Configuration

### Menu Items Customization
Modify menu items in `ViceScreenPresentation.kt`: 
```kotlin
private fun initMenuHandlers() {
    viewBinding.btnBurger.setOnClickListener { onClientClick("Burger") }
    viewBinding.btnFries.setOnClickListener { onClientClick("French fries") }
    viewBinding.btnSoda.setOnClickListener { onClientClick("Soda") }
}
```

## Best Practices Implemented

- **Single Source of Truth**: Centralized state management in MainActivity
- **Error Handling**: Exception handling for display operations
- **Memory Management**: Lifecycle management for Presentation objects
- **UI Responsiveness**: View updates and rendering
- **Code Organization**: Separation of concerns between components

## Extension Possibilities

- **Payment Integration**: Payment processing
- **Receipt Generation**: Receipt printing
- **Inventory Management**: Inventory systems integration
- **Multi-language Support**: Internationalization
- **Analytics**: Usage analytics and reporting
- **Cloud Sync**: Cloud-based order synchronization

## License

This project is intended for educational and commercial use. Please ensure compliance with applicable regulations for POS systems in your jurisdiction.

## Contributing

Follow standard Android development practices when contributing.

---

**Note**: This application demonstrates Android Presentation API usage for POS environments.