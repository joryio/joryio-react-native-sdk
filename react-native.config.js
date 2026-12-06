/**
 * React Native autolinking manifest.
 *
 * WITHOUT THIS FILE the package is silently skipped: the app compiles, the JS
 * module resolves, `Joryio.track()` returns without complaint, and the APK
 * contains zero SDK classes. Nothing fails - you simply get no data, and the
 * only way to find out is to decompile the APK or notice an empty dashboard.
 *
 * Reported from a production integration (2026-08-23), which had to add this
 * file by hand after every re-vendor.
 */
module.exports = {
  dependency: {
    platforms: {
      android: {
        sourceDir: 'android',
        packageImportPath: 'import io.joryio.reactnative.JoryioPackage;',
        packageInstance: 'new JoryioPackage()',
      },
      // No podspecPath: the React Native CLI finds the podspec itself (the one
      // *.podspec in this package's root) and has refused the key in a
      // dependency's config since long before 0.75 - every Metro start printed
      // 'warn Package @joryio/react-native-sdk contains invalid configuration:
      // "dependency.platforms.ios.podspecPath" is not allowed' (found testing
      // 1.5.0-beta.1 on the demo apps, RN 0.75.4 / CLI 14). The only keys the
      // CLI accepts here are scriptPhases and configurations. Kept as an empty
      // object, not null: null turns iOS autolinking off.
      ios: {},
    },
  },
};
