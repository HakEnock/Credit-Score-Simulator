global.codexFlattenDocument = app.trustedFunction(function (sourceName, outputPath) {
    app.beginPriv();
    try {
        var target = null;
        for (var i = 0; i < app.activeDocs.length; i++) {
            if (app.activeDocs[i].documentFileName === sourceName) {
                target = app.activeDocs[i];
                break;
            }
        }

        if (!target) {
            return "ERROR: target document not found";
        }

        target.flattenPages();
        target.saveAs({ cPath: outputPath });
        return "OK pages=" + target.numPages;
    } catch (error) {
        return "ERROR: " + error.toString();
    } finally {
        app.endPriv();
    }
});
