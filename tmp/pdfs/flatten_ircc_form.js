var target = null;
for (var i = 0; i < app.activeDocs.length; i++) {
    if (app.activeDocs[i].documentFileName === "filled-interactive.pdf") {
        target = app.activeDocs[i];
        break;
    }
}

if (!target) {
    throw new Error("Target document not found");
}

target.flattenPages();
target.saveAs({
    cPath: "/private/tmp/codex-study-permit.b1Tkcr/flattened-by-acrobat.pdf"
});

"OK pages=" + target.numPages;
