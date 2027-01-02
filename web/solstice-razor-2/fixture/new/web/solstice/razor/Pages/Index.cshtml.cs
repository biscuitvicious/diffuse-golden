using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Mvc.RazorPages;
using SolsticeRazor.Models;
using SolsticeRazor.Services;

namespace SolsticeRazor.Pages;

public sealed class IndexModel : PageModel
{
    private readonly IAlmanacService _almanac;

    public IndexModel(IAlmanacService almanac) => _almanac = almanac;

    [BindProperty(SupportsGet = true)]
    public string? Band { get; set; }

    public IReadOnlyList<Station> Stations { get; private set; } = [];

    public void OnGet()
    {
        var all = _almanac.GetStations();
        Stations = string.IsNullOrWhiteSpace(Band)
            ? all
            : all.Where(s => s.Band == Band).ToList();
    }
}
