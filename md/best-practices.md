## Miscellaneous

> Do not intercept back at the root (for example, MainActivity.kt)

https://developer.android.com/codelabs/predictive-back#4

## Personal best practices

### Personal best practices for Gradle and JVM

[agp-and-gradle-and-jdk.md](agp-and-gradle-and-jdk.md)

### Personal best practices for Jetpack Compose

[jetpack-compose.md](jetpack-compose.md)

### Personal best practices for Hilt

Select the first of the following options that applies to your use case.

1. If you want to inject your own class, constructor-inject it.
1. If you want to inject an interface, you have a class that implements the interface, and you can
   instantiate the class without any additional code, use @Binds.
1. Otherwise, use `@Provides`.

## Use A rather than B for simplicity (except for Jetpack Compose)

 A                                        | B                                                           | Note                                                                                                     
------------------------------------------|-------------------------------------------------------------|----------------------------------------------------------------------------------------------------------
 `View.resources`                         | `View.context.resources`                                    |                                                                                                          
 `Activity.getString(...)`                | `Activity.resources.getString(...)`                         |                                                                                                          
 `String.toUri()`                         | `Uri.parse(...)`                                            |                                                                                                          
 `bundleOf(...)`                          | `Bundle().apply { ... }`                                    |                                                                                                          
 `CharSequence.isDigitsOnly()`            | (old-school ways to check if a string contains only digits) |                                                                                                          
 `Intent.getStringExtra("foo")`           | `Intent.extras?.getString("foo")`                           | The same goes for other types; on API 33+, use typed `getParcelableExtra(name, Class)` and `getSerializableExtra(name, Class)`. 

Note: `Uri.encode()` and `URLEncoder.encode()` are not interchangeable. `Uri.encode()` percent-encodes spaces as `%20` for URI components, whereas `URLEncoder.encode(s, Charsets.UTF_8)` encodes `application/x-www-form-urlencoded` data (using `+` for spaces; on API 33+, pass `Charsets.UTF_8` directly without `.name()`).
