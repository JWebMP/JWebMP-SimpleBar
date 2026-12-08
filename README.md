# JWebMP Simple Bar

JWebMP plugin for [SimpleBar](https://github.com/Grsmto/simplebar), which replaces the browser scrollbar with a CSS styled
one and keeps native scrolling. The plugin generates the `<ngx-simplebar>` component of the
[`simplebar-angular`](https://www.npmjs.com/package/simplebar-angular) npm package (3.3.2, on `simplebar-core` 1.3.2 /
SimpleBar 6.3) for the generated Angular 22 application.

Java 25, Maven 4, JPMS module `com.jwebmp.plugins.simplebar`, Maven coordinates `com.jwebmp.plugins:simple-bar`.

## What the plugin registers

`SimpleBarPageConfigurator` declares `@TsDependency("simplebar-angular", "^3.3.2")` and nothing else. The Angular component
carries its own stylesheet (`ViewEncapsulation.None`), sets `data-simplebar="init"` on its host and unmounts the library in
`ngOnDestroy`, so no `@NgScript` or `@NgStyleSheet` is needed. `SimpleBar` adds the `SimplebarAngularModule` to the `imports`
of the generated standalone component, because `simplebar-angular` declares its component in an NgModule rather than as a
standalone component.

`simplebar-angular` peers on `@angular/core` / `@angular/common` `>=12`. It is published as partial-Ivy output built with
Angular 18.0.3, which Angular 22 links; a production `ng build` (Angular 22.3.2, `@angular/build` 22.2.4, TypeScript 6.0.3,
`strictTemplates`) and a run in headless Chrome 158 were checked, see below.

## Usage

```java
SimpleBar<?> list = new SimpleBar<>();
list.getCss().getDimensions().setMaxHeight(200);   // the area needs a bounded size, otherwise it never overflows
list.setOptions(new SimpleBarOptions<>()
        .setAutoHide(false)
        .setForceVisible(SimpleBarAxis.Y)
        .setScrollbarMinSize(40)
        .setAriaLabel("Order list"));
list.add(new DivSimple<>().setText("row 1"));
```

renders `<ngx-simplebar [options]="{autoHide:false,forceVisible:'y',scrollbarMinSize:40,ariaLabel:'Order list'}">`. Options are
bound as an object with `[options]`; a plain `options="..."` attribute would hand the library a string, which is what the
pre-port wrapper rendered.

Only options that are set are rendered. `setScrollbarMinSize`/`setScrollbarMaxSize` reject negative values, `setTabIndex`
rejects values below -1, `setAriaLabel` rejects blank text and characters that cannot be rendered into the template, and
`setOptions`/`validate()` reject a non-zero maximum scrollbar size smaller than the minimum with an
`IllegalArgumentException`. All fluent setters return the generic self type `J`.

## Notes

- A page renderer failure while initialising a component is logged and the component is dropped from the page, so options that
  become inconsistent after `setOptions` leave the area out of the served page instead of serving a broken template.
- `simplebar-core` depends on `lodash ^4.17.21`; a fresh install resolves 4.18.x, which carries the fix for the open upstream
  request SimpleBar issue 732.
- The DOM node options (`scrollableNode`, `contentNode`) and the `classNames` map are not exposed.
